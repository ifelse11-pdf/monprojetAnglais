<script>
  import { onMount, untrack } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';
  import { navigate } from '../lib/router.svelte.js';
  import { levels, categories } from '../lib/constants.js';

  let { params } = $props();

  // La page est recréée à chaque changement d'URL : on lit l'id une seule fois.
  const id = untrack(() => params.id);
  const isNew = !id;
  const emptyPhrase = () => ({ id: null, arabic: '', darija: '', phonetic: '', french: '' });
  const emptyQuestion = () => ({ id: null, prompt: '', optionsText: '', answer: '' });

  let form = $state({
    title: '',
    description: '',
    level: 'debutant',
    category: 'premiers-mots',
    duration: 10,
    published: true,
    phrases: [emptyPhrase()],
    quiz: [emptyQuestion()],
  });
  let loading = $state(!isNew);
  let saving = $state(false);
  let error = $state('');

  const splitOptions = (text) =>
    text
      .split('\n')
      .map((o) => o.trim())
      .filter(Boolean);

  onMount(async () => {
    if (isNew || !auth.isAdmin) return;
    try {
      const data = await api.get(`/admin/lessons/${id}`);
      form = {
        title: data.title,
        description: data.description,
        level: data.level,
        category: data.category,
        duration: data.duration,
        published: data.published,
        phrases: data.phrases.map((p) => ({ ...p, arabic: p.arabic ?? '' })),
        quiz: data.quiz.map((q) => ({
          id: q.id,
          prompt: q.prompt,
          optionsText: q.options.join('\n'),
          answer: q.answer,
        })),
      };
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  });

  async function save(event) {
    event.preventDefault();
    saving = true;
    error = '';
    const payload = {
      title: form.title,
      description: form.description,
      level: form.level,
      category: form.category,
      duration: Number(form.duration),
      published: form.published,
      phrases: form.phrases,
      quiz: form.quiz.map((q) => ({
        id: q.id,
        prompt: q.prompt,
        options: splitOptions(q.optionsText),
        answer: q.answer,
      })),
    };
    try {
      if (isNew) await api.post('/admin/lessons', payload);
      else await api.put(`/admin/lessons/${id}`, payload);
      navigate('/admin');
    } catch (e) {
      error = e.message;
      saving = false;
    }
  }

  const removeAt = (list, i) => list.splice(i, 1);
</script>

{#if !auth.isAdmin}
  <div class="empty"><p style="font-weight: 800">Espace réservé aux administrateurs.</p></div>
{:else if loading}
  <div class="spinner" role="status" aria-label="Chargement"></div>
{:else}
  <a href="#/admin" class="muted" style="font-size: 13px; font-weight: 800">← Retour aux leçons</a>
  <h1 class="title-lg mt-1">{isNew ? 'Nouvelle leçon' : 'Modifier la leçon'}</h1>

  <form class="grid mt-3" onsubmit={save} style="gap: 24px">
    <section class="card grid">
      <label class="field">Titre <input type="text" bind:value={form.title} required /></label>
      <label class="field">
        Description courte
        <textarea bind:value={form.description} maxlength="500" required></textarea>
      </label>
      <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(160px, 1fr))">
        <label class="field">
          Niveau
          <select bind:value={form.level}>
            {#each levels as l}<option value={l.code}>{l.label}</option>{/each}
          </select>
        </label>
        <label class="field">
          Thème
          <select bind:value={form.category}>
            {#each categories as c}<option value={c.code}>{c.label}</option>{/each}
          </select>
        </label>
        <label class="field">
          Durée (minutes)
          <input type="number" min="1" max="120" bind:value={form.duration} required />
        </label>
      </div>
      <label class="row" style="font-weight: 800; font-size: 14px">
        <input type="checkbox" bind:checked={form.published} /> Leçon publiée (visible par les apprenants)
      </label>
    </section>

    <section class="card">
      <div class="row between">
        <h2 class="title-md">Phrases</h2>
        <button type="button" class="btn btn-soft btn-sm" onclick={() => form.phrases.push(emptyPhrase())}>
          + Ajouter une phrase
        </button>
      </div>
      <div class="grid mt-2">
        {#each form.phrases as phrase, i}
          <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); align-items: end">
            <label class="field">Arabe <input class="ar" type="text" bind:value={phrase.arabic} /></label>
            <label class="field">Darija <input type="text" bind:value={phrase.darija} required /></label>
            <label class="field">Prononciation <input type="text" bind:value={phrase.phonetic} required /></label>
            <label class="field">Français <input type="text" bind:value={phrase.french} required /></label>
            <button
              type="button"
              class="btn btn-outline btn-sm"
              disabled={form.phrases.length === 1}
              onclick={() => removeAt(form.phrases, i)}
            >
              Retirer
            </button>
          </div>
        {/each}
      </div>
    </section>

    <section class="card">
      <div class="row between">
        <h2 class="title-md">Quiz</h2>
        <button type="button" class="btn btn-soft btn-sm" onclick={() => form.quiz.push(emptyQuestion())}>
          + Ajouter une question
        </button>
      </div>
      <div class="grid mt-2" style="gap: 20px">
        {#each form.quiz as question, i}
          <div class="grid" style="padding-bottom: 20px; border-bottom: 1px solid var(--line)">
            <label class="field">Question <input type="text" bind:value={question.prompt} required /></label>
            <label class="field">
              Options (une par ligne, 2 à 4)
              <textarea bind:value={question.optionsText} required></textarea>
            </label>
            <label class="field">
              Bonne réponse
              <select bind:value={question.answer} required>
                <option value="" disabled>Choisir…</option>
                {#each splitOptions(question.optionsText) as option}
                  <option value={option}>{option}</option>
                {/each}
              </select>
            </label>
            <div>
              <button
                type="button"
                class="btn btn-outline btn-sm"
                disabled={form.quiz.length === 1}
                onclick={() => removeAt(form.quiz, i)}
              >
                Retirer la question
              </button>
            </div>
          </div>
        {/each}
      </div>
    </section>

    {#if error}<p class="alert alert-error" role="alert">{error}</p>{/if}

    <div class="row">
      <button class="btn btn-red" type="submit" disabled={saving}>{saving ? 'Enregistrement…' : 'Enregistrer'}</button>
      <a class="btn btn-outline" href="#/admin">Annuler</a>
    </div>
  </form>
{/if}
