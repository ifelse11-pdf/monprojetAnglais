<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';
  import { speak, speechSupported } from '../lib/speech.js';
  import LessonCard from '../components/lessonCard.svelte';

  let lessons = $state([]);
  let daily = $state(null);
  let progress = $state(null);
  let loading = $state(true);
  let error = $state('');

  const statusOf = (lesson) => progress?.lessons.find((s) => s.lessonId === lesson.id) ?? null;
  const upcoming = $derived(lessons.filter((l) => !statusOf(l)?.completed).slice(0, 3));
  const next = $derived(upcoming[0]);

  onMount(async () => {
    try {
      [lessons, daily, progress] = await Promise.all([
        api.get('/lessons'),
        api.get('/phrases/daily').catch(() => null),
        auth.user ? api.get('/progress') : Promise.resolve(null),
      ]);
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  });
</script>

<section class="layout-hero">
  <div class="hero">
    <span class="badge" style="color: #d8eadf">Ton parcours personnalisé</span>
    <h1 class="title-xl" style="margin-top: 18px">
      Le darija,<br /><span class="accent">b’chwiya b’chwiya.</span>
    </h1>
    <p style="margin-top: 18px; max-width: 440px; font-size: 14px; line-height: 1.6; color: #c7d8ce">
      Des expressions vraiment utilisées au Maroc, expliquées simplement en français.
    </p>
    <a class="btn btn-light" style="margin-top: 26px" href={next ? '#/lecons/' + next.slug : '#/lecons'}>
      {progress?.completedLessons ? 'Continuer ma leçon' : 'Commencer à apprendre'}
    </a>
  </div>

  <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(200px, 1fr))">
    {#if progress}
      <article class="card">
        <p class="eyebrow" style="color: #858d85">Progression</p>
        <div class="row between" style="align-items: flex-end; margin-top: 14px">
          <p class="stat-value">{progress.percent}%</p>
          <p class="muted" style="font-size: 12px; font-weight: 800">
            {progress.completedLessons}/{progress.totalLessons} leçons
          </p>
        </div>
        <div class="bar mt-2"><span style={`width: ${progress.percent}%`}></span></div>
      </article>
      <article class="stat" style="background: #e9b8a9">
        <p class="eyebrow" style="color: #76362c">Mots maîtrisés</p>
        <p class="stat-value" style="color: #381f1a; margin-top: 10px">{progress.masteredPhrases}</p>
        <p style="font-size: 12px; font-weight: 800; color: #76362c">sur {progress.totalPhrases} expressions</p>
      </article>
      <article class="stat" style="background: var(--yellow)">
        <p class="eyebrow" style="color: #715813">Série en cours</p>
        <p class="stat-value" style="color: var(--green); margin-top: 10px">
          {progress.streak} jour{progress.streak > 1 ? 's' : ''}
        </p>
        <p style="font-size: 12px; font-weight: 800; color: #715813">
          {progress.streak ? 'Continue comme ça !' : 'Fais une leçon aujourd’hui'}
        </p>
      </article>
    {:else}
      <article class="card" style="grid-column: 1 / -1">
        <p class="eyebrow">Compte gratuit</p>
        <h2 class="title-md" style="margin-top: 8px">Sauvegarde ta progression</h2>
        <p class="muted mt-1" style="font-size: 14px; line-height: 1.5">
          Suis tes leçons validées, tes mots maîtrisés et ta série de jours consécutifs.
        </p>
        <a class="btn mt-2" href="#/inscription">Créer mon compte</a>
      </article>
    {/if}
  </div>
</section>

{#if error}<p class="alert alert-error mt-3" role="alert">{error}</p>{/if}

<section class="mt-4">
  <div class="row between" style="align-items: flex-end">
    <div>
      <p class="eyebrow">Programme du jour</p>
      <h2 class="title-lg" style="margin-top: 8px">Tes prochaines leçons</h2>
    </div>
    <a class="btn btn-outline btn-sm hide-sm" href="#/lecons">Voir toutes les leçons</a>
  </div>

  {#if loading}
    <div class="spinner" role="status" aria-label="Chargement"></div>
  {:else if upcoming.length}
    <div class="grid grid-3 mt-3">
      {#each upcoming as lesson, i}
        <LessonCard {lesson} status={statusOf(lesson)} index={lessons.indexOf(lesson)} dark={i === 0} />
      {/each}
    </div>
  {:else if lessons.length}
    <div class="empty mt-3"><p style="font-weight: 800">Bravo, tu as validé toutes les leçons !</p></div>
  {:else}
    <div class="empty mt-3">
      <p style="font-weight: 800">Les premières leçons arrivent.</p>
      <p class="muted mt-1" style="font-size: 14px">Ajoute du contenu depuis l’espace d’administration.</p>
    </div>
  {/if}
</section>

{#if daily}
  <section class="mt-4">
    <article
      style="position: relative; overflow: hidden; border-radius: 30px; background: var(--yellow); padding: 28px"
    >
      <p class="eyebrow" style="color: #735c17">L’expression du jour</p>
      {#if daily.phrase.arabic}
        <p class="ar" style="font-size: 38px; color: var(--green); margin-top: 8px; direction: ltr">
          {daily.phrase.arabic}
        </p>
      {/if}
      <p class="title-lg" style="color: var(--green); margin-top: 4px">{daily.phrase.darija}</p>
      <p style="margin-top: 6px; font-size: 14px; font-weight: 800; color: #735c17">[{daily.phrase.phonetic}]</p>
      <div class="row between" style="margin-top: 22px; padding-top: 16px; border-top: 1px solid #c9a22d">
        <p style="font-weight: 800">{daily.phrase.french}</p>
        <div class="row">
          <a class="btn btn-sm" href={'#/lecons/' + daily.lessonSlug}>{daily.lessonTitle}</a>
          {#if speechSupported}
            <button
              class="icon-btn"
              type="button"
              aria-label="Écouter la prononciation"
              onclick={() => speak(daily.phrase.arabic || daily.phrase.darija)}
            >
              SON
            </button>
          {/if}
        </div>
      </div>
    </article>
  </section>
{/if}
