<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';
  import { levelLabel, categoryLabel } from '../lib/constants.js';

  let lessons = $state([]);
  let loading = $state(true);
  let error = $state('');

  async function load() {
    try {
      lessons = await api.get('/admin/lessons');
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  }

  async function remove(lesson) {
    if (!confirm(`Supprimer définitivement « ${lesson.title} » ?`)) return;
    try {
      await api.delete(`/admin/lessons/${lesson.id}`);
      lessons = lessons.filter((l) => l.id !== lesson.id);
    } catch (e) {
      error = e.message;
    }
  }

  onMount(() => {
    if (auth.isAdmin) load();
  });
</script>

{#if !auth.isAdmin}
  <div class="empty">
    <p style="font-weight: 800">Espace réservé aux administrateurs.</p>
    <a class="btn mt-2" href="#/connexion">Connexion</a>
  </div>
{:else}
  <div class="row between wrap">
    <div>
      <p class="eyebrow">Administration</p>
      <h1 class="title-lg" style="margin-top: 8px">Gérer les leçons</h1>
    </div>
    <a class="btn btn-red" href="#/admin/nouvelle">+ Nouvelle leçon</a>
  </div>

  {#if error}<p class="alert alert-error mt-2" role="alert">{error}</p>{/if}

  {#if loading}
    <div class="spinner" role="status" aria-label="Chargement"></div>
  {:else}
    <div class="card table-wrap mt-3" style="padding: 8px">
      <table class="table">
        <thead>
          <tr><th>Titre</th><th>Niveau</th><th>Thème</th><th>Contenu</th><th>Statut</th><th></th></tr>
        </thead>
        <tbody>
          {#each lessons as lesson (lesson.id)}
            <tr>
              <td style="font-weight: 800">{lesson.title}</td>
              <td>{levelLabel(lesson.level)}</td>
              <td>{categoryLabel(lesson.category)}</td>
              <td class="muted">{lesson.phraseCount} phrases · {lesson.questionCount} questions</td>
              <td>
                <span class="badge" class:badge-ok={lesson.published}>{lesson.published ? 'Publiée' : 'Brouillon'}</span>
              </td>
              <td>
                <div class="row" style="justify-content: flex-end">
                  <a class="btn btn-soft btn-sm" href={'#/admin/' + lesson.id}>Modifier</a>
                  <button class="btn btn-outline btn-sm" onclick={() => remove(lesson)}>Supprimer</button>
                </div>
              </td>
            </tr>
          {:else}
            <tr><td colspan="6" class="muted" style="text-align: center">Aucune leçon pour le moment.</td></tr>
          {/each}
        </tbody>
      </table>
    </div>
  {/if}
{/if}
