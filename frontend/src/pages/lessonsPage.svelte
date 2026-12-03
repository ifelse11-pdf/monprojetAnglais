<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';
  import { levels, categories, fold } from '../lib/constants.js';
  import LessonCard from '../components/lessonCard.svelte';

  let lessons = $state([]);
  let progress = $state(null);
  let loading = $state(true);
  let error = $state('');

  let search = $state('');
  let level = $state('');
  let category = $state('');

  const statusOf = (lesson) => progress?.lessons.find((s) => s.lessonId === lesson.id) ?? null;

  const filtered = $derived(
    lessons.filter(
      (l) =>
        (!level || l.level === level) &&
        (!category || l.category === category) &&
        (!search || fold(l.title + ' ' + l.description).includes(fold(search))),
    ),
  );

  onMount(async () => {
    try {
      [lessons, progress] = await Promise.all([
        api.get('/lessons'),
        auth.user ? api.get('/progress') : Promise.resolve(null),
      ]);
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  });
</script>

<p class="eyebrow">Catalogue</p>
<h1 class="title-lg" style="margin-top: 8px">Toutes les leçons</h1>

<div class="card mt-3" style="padding: 18px">
  <label class="field">
    Rechercher
    <input type="search" placeholder="Ex. : taxi, merci, thé…" bind:value={search} />
  </label>
  <div class="row wrap mt-2">
    <span class="muted" style="font-size: 12px; font-weight: 800">Niveau</span>
    <button class="chip" class:on={level === ''} onclick={() => (level = '')}>Tous</button>
    {#each levels as l}
      <button class="chip" class:on={level === l.code} onclick={() => (level = l.code)}>{l.label}</button>
    {/each}
  </div>
  <div class="row wrap mt-1">
    <span class="muted" style="font-size: 12px; font-weight: 800">Thème</span>
    <button class="chip" class:on={category === ''} onclick={() => (category = '')}>Tous</button>
    {#each categories as c}
      <button class="chip" class:on={category === c.code} onclick={() => (category = c.code)}>{c.label}</button>
    {/each}
  </div>
</div>

{#if error}<p class="alert alert-error mt-3" role="alert">{error}</p>{/if}

{#if loading}
  <div class="spinner" role="status" aria-label="Chargement"></div>
{:else if filtered.length}
  <div class="grid grid-3 mt-3">
    {#each filtered as lesson (lesson.id)}
      <LessonCard {lesson} status={statusOf(lesson)} index={lessons.indexOf(lesson)} />
    {/each}
  </div>
{:else}
  <div class="empty mt-3">Aucune leçon ne correspond à ta recherche.</div>
{/if}
