<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';

  let progress = $state(null);
  let lessons = $state([]);
  let error = $state('');

  const statusOf = (lesson) => progress?.lessons.find((s) => s.lessonId === lesson.id) ?? null;

  onMount(async () => {
    if (!auth.user) return;
    try {
      [progress, lessons] = await Promise.all([api.get('/progress'), api.get('/lessons')]);
    } catch (e) {
      error = e.message;
    }
  });
</script>

<p class="eyebrow">Suivi</p>
<h1 class="title-lg" style="margin-top: 8px">Ma progression</h1>

{#if !auth.user}
  <div class="empty mt-3">
    <p style="font-weight: 800">Connecte-toi pour suivre ta progression.</p>
    <div class="row mt-2" style="justify-content: center">
      <a class="btn" href="#/connexion">Connexion</a>
      <a class="btn btn-soft" href="#/inscription">Créer un compte</a>
    </div>
  </div>
{:else if error}
  <p class="alert alert-error mt-3" role="alert">{error}</p>
{:else if !progress}
  <div class="spinner" role="status" aria-label="Chargement"></div>
{:else}
  <div class="grid mt-3" style="grid-template-columns: repeat(auto-fit, minmax(220px, 1fr))">
    <article class="card">
      <p class="eyebrow" style="color: #858d85">Leçons validées</p>
      <p class="stat-value mt-1">{progress.completedLessons}<span class="muted" style="font-size: 20px">/{progress.totalLessons}</span></p>
      <div class="bar mt-2"><span style={`width: ${progress.percent}%`}></span></div>
    </article>
    <article class="stat" style="background: #e9b8a9">
      <p class="eyebrow" style="color: #76362c">Mots maîtrisés</p>
      <p class="stat-value" style="color: #381f1a; margin-top: 8px">{progress.masteredPhrases}</p>
      <p style="font-size: 12px; font-weight: 800; color: #76362c">sur {progress.totalPhrases}</p>
    </article>
    <article class="stat" style="background: var(--yellow)">
      <p class="eyebrow" style="color: #715813">Série</p>
      <p class="stat-value" style="color: var(--green); margin-top: 8px">{progress.streak} j</p>
      <p style="font-size: 12px; font-weight: 800; color: #715813">jours consécutifs</p>
    </article>
  </div>

  <section class="card mt-3">
    <h2 class="title-md">Détail par leçon</h2>
    <div class="grid mt-2">
      {#each lessons as lesson (lesson.id)}
        {@const s = statusOf(lesson)}
        <a href={'#/lecons/' + lesson.slug} class="row between" style="gap: 20px">
          <div style="flex: 1; min-width: 0">
            <p style="font-weight: 800">{lesson.title}</p>
            <div class="bar" style="margin-top: 6px"><span style={`width: ${s?.bestPercent ?? 0}%`}></span></div>
          </div>
          <span class="badge" class:badge-ok={s?.completed}>
            {s ? `${s.bestPercent}% · ${s.attempts} essai${s.attempts > 1 ? 's' : ''}` : 'À faire'}
          </span>
        </a>
      {/each}
    </div>
  </section>
{/if}
