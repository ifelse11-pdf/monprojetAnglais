<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { levelLabel, categoryLabel } from '../lib/constants.js';
  import PhraseCard from '../components/phraseCard.svelte';
  import QuizPlayer from '../components/quizPlayer.svelte';

  let { params } = $props();

  let lesson = $state(null);
  let error = $state('');
  let tab = $state('vocabulary');
  let hideFrench = $state(false);

  onMount(async () => {
    try {
      lesson = await api.get(`/lessons/${encodeURIComponent(params.slug)}`);
    } catch (e) {
      error = e.message;
    }
  });
</script>

<a href="#/lecons" class="muted" style="font-size: 13px; font-weight: 800">← Toutes les leçons</a>

{#if error}
  <p class="alert alert-error mt-2" role="alert">{error}</p>
{:else if !lesson}
  <div class="spinner" role="status" aria-label="Chargement"></div>
{:else}
  <header class="mt-2">
    <div class="row wrap">
      <span class="badge">{levelLabel(lesson.level)}</span>
      <span class="badge">{categoryLabel(lesson.category)}</span>
      <span class="badge">{lesson.duration} min</span>
    </div>
    <h1 class="title-xl" style="margin-top: 14px; font-size: clamp(30px, 5vw, 46px)">{lesson.title}</h1>
    <p class="muted mt-1" style="max-width: 620px; line-height: 1.55">{lesson.description}</p>
  </header>

  <div class="row between wrap mt-3">
    <div class="tabs" role="tablist">
      <button role="tab" aria-selected={tab === 'vocabulary'} class:on={tab === 'vocabulary'} onclick={() => (tab = 'vocabulary')}>
        Vocabulaire ({lesson.phrases.length})
      </button>
      <button role="tab" aria-selected={tab === 'quiz'} class:on={tab === 'quiz'} onclick={() => (tab = 'quiz')}>
        Quiz ({lesson.quiz.length})
      </button>
    </div>
    {#if tab === 'vocabulary'}
      <label class="row" style="font-size: 13px; font-weight: 800; cursor: pointer">
        <input type="checkbox" bind:checked={hideFrench} />
        Masquer le français (auto-test)
      </label>
    {/if}
  </div>

  <div class="mt-3">
    {#if tab === 'vocabulary'}
      <div class="grid grid-3">
        {#each lesson.phrases as phrase (phrase.id)}
          <PhraseCard {phrase} {hideFrench} />
        {/each}
      </div>
      <div class="mt-3">
        <button class="btn btn-red" onclick={() => (tab = 'quiz')}>Passer au quiz</button>
      </div>
    {:else}
      <QuizPlayer {lesson} />
    {/if}
  </div>
{/if}
