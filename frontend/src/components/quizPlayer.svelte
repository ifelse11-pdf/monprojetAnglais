<script>
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';

  let { lesson } = $props();

  let step = $state(0);
  let answers = $state({});
  let result = $state(null);
  let loading = $state(false);
  let error = $state('');

  const total = $derived(lesson.quiz.length);
  const question = $derived(lesson.quiz[step]);
  const isLast = $derived(step === total - 1);
  const correctionFor = (id) => result?.corrections.find((c) => c.questionId === id);

  async function submit() {
    loading = true;
    error = '';
    try {
      result = await api.post(`/lessons/${lesson.slug}/quiz`, {
        answers: lesson.quiz.map((q) => ({ questionId: q.id, answer: answers[q.id] ?? '' })),
      });
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  }

  function restart() {
    step = 0;
    answers = {};
    result = null;
    error = '';
  }
</script>

{#if total === 0}
  <div class="empty">Cette leçon n'a pas encore de quiz.</div>
{:else if result}
  <section class="card" aria-live="polite">
    <p class="eyebrow">Résultat</p>
    <p class="title-xl" style="margin-top: 10px">{result.score}/{result.total}</p>
    <div class="bar mt-2"><span style={`width: ${result.percent}%`}></span></div>
    <p class="mt-2" style="font-weight: 700">
      {#if result.passed}
        Bravo, leçon validée ! Tu maîtrises ces expressions à {result.percent} %.
      {:else}
        Presque ! Il faut au moins 60 % pour valider. Relis le vocabulaire et réessaie.
      {/if}
    </p>

    {#if auth.user}
      <p class="alert alert-ok mt-2">Ta progression a été enregistrée.</p>
    {:else}
      <p class="alert alert-info mt-2">
        <a href="#/connexion" style="text-decoration: underline">Connecte-toi</a> pour sauvegarder tes résultats et suivre ta série.
      </p>
    {/if}

    <div class="grid mt-3">
      {#each lesson.quiz as q}
        {@const c = correctionFor(q.id)}
        <div class="card" class:review-ok={c?.correct} class:review-ko={!c?.correct} style="padding: 16px 20px">
          <p style="font-weight: 800">{q.prompt}</p>
          <p class="muted" style="margin-top: 4px; font-size: 14px">
            Ta réponse : <strong>{answers[q.id] || '—'}</strong>
            {#if !c?.correct}
              · Bonne réponse : <strong style="color: var(--green)">{c?.correctAnswer}</strong>
            {/if}
          </p>
        </div>
      {/each}
    </div>

    <div class="row wrap mt-3">
      <button class="btn" onclick={restart}>Recommencer le quiz</button>
      <a class="btn btn-soft" href="#/lecons">Autres leçons</a>
    </div>
  </section>
{:else}
  <section class="card">
    <div class="row between">
      <p class="eyebrow">Question {step + 1} / {total}</p>
      <div class="bar" style="width: 140px"><span style={`width: ${((step + 1) / total) * 100}%`}></span></div>
    </div>
    <h2 class="title-lg" style="margin-top: 14px">{question.prompt}</h2>

    <div class="grid mt-3" role="radiogroup" aria-label="Réponses possibles">
      {#each question.options as option}
        <button
          type="button"
          role="radio"
          aria-checked={answers[question.id] === option}
          class="option"
          class:selected={answers[question.id] === option}
          onclick={() => (answers[question.id] = option)}
        >
          {option}
        </button>
      {/each}
    </div>

    {#if error}<p class="alert alert-error mt-2" role="alert">{error}</p>{/if}

    <div class="row between mt-3">
      <button class="btn btn-outline" disabled={step === 0} onclick={() => step--}>Précédent</button>
      {#if isLast}
        <button class="btn btn-red" disabled={loading || Object.keys(answers).length < total} onclick={submit}>
          {loading ? 'Correction…' : 'Valider mes réponses'}
        </button>
      {:else}
        <button class="btn" disabled={!answers[question.id]} onclick={() => step++}>Suivant</button>
      {/if}
    </div>
  </section>
{/if}
