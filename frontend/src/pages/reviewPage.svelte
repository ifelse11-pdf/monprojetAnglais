<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { auth } from '../lib/auth.svelte.js';
  import { speak, speechSupported } from '../lib/speech.js';

  let cards = $state([]);
  let index = $state(0);
  let flipped = $state(false);
  let known = $state(0);
  let loading = $state(true);
  let error = $state('');

  const card = $derived(cards[index]);
  const finished = $derived(cards.length > 0 && index >= cards.length);

  async function load() {
    loading = true;
    error = '';
    try {
      cards = await api.get('/review/deck?limit=10');
      index = 0;
      known = 0;
      flipped = false;
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  }

  async function answer(mastered) {
    if (mastered) known++;
    if (auth.user) {
      api.put(`/review/phrases/${card.phrase.id}`, { mastered }).catch(() => {});
    }
    index++;
    flipped = false;
  }

  onMount(load);
</script>

<p class="eyebrow">Révision</p>
<h1 class="title-lg" style="margin-top: 8px">Cartes mémoire</h1>
<p class="muted mt-1" style="max-width: 560px">
  Retourne la carte, devine la traduction, puis dis si tu la connaissais. Les expressions à revoir reviennent en priorité.
</p>

{#if !auth.user}
  <p class="alert alert-info mt-2">
    <a href="#/connexion" style="text-decoration: underline">Connecte-toi</a> pour enregistrer les mots que tu maîtrises.
  </p>
{/if}
{#if error}<p class="alert alert-error mt-2" role="alert">{error}</p>{/if}

<div class="mt-3" style="max-width: 640px">
  {#if loading}
    <div class="spinner" role="status" aria-label="Chargement"></div>
  {:else if finished}
    <div class="card" style="text-align: center">
      <p class="eyebrow">Session terminée</p>
      <p class="title-xl mt-1">{known}/{cards.length}</p>
      <p class="muted mt-1">expressions que tu connaissais.</p>
      <div class="row mt-3" style="justify-content: center">
        <button class="btn" onclick={load}>Nouvelle session</button>
        <a class="btn btn-soft" href="#/lecons">Retour aux leçons</a>
      </div>
    </div>
  {:else if card}
    <div class="row between">
      <p class="muted" style="font-size: 13px; font-weight: 800">Carte {index + 1} / {cards.length}</p>
      <p class="muted" style="font-size: 12px">{card.lessonTitle}</p>
    </div>
    <div class="bar mt-1"><span style={`width: ${(index / cards.length) * 100}%`}></span></div>

    <button
      type="button"
      class="flash mt-2"
      class:back={flipped}
      aria-label={flipped ? 'Voir le darija' : 'Voir la traduction'}
      onclick={() => (flipped = !flipped)}
    >
      {#if flipped}
        <div>
          <p class="eyebrow" style="color: var(--yellow)">Français</p>
          <p class="title-lg mt-1">{card.phrase.french}</p>
        </div>
      {:else}
        <div>
          {#if card.phrase.arabic}<p class="ar" style="font-size: 42px; direction: ltr">{card.phrase.arabic}</p>{/if}
          <p class="title-lg">{card.phrase.darija}</p>
          <p style="margin-top: 6px; font-size: 14px; font-weight: 800; opacity: .7">[{card.phrase.phonetic}]</p>
          <p class="muted mt-2" style="font-size: 12px; font-weight: 700; color: inherit; opacity: .6">Touche pour retourner</p>
        </div>
      {/if}
    </button>

    <div class="row between wrap mt-2">
      {#if speechSupported}
        <button class="btn btn-outline btn-sm" onclick={() => speak(card.phrase.arabic || card.phrase.darija)}>Écouter</button>
      {:else}
        <span></span>
      {/if}
      <div class="row">
        <button class="btn btn-red" onclick={() => answer(false)}>À revoir</button>
        <button class="btn" onclick={() => answer(true)}>Je la connais</button>
      </div>
    </div>
  {:else}
    <div class="empty">Aucune carte disponible pour le moment.</div>
  {/if}
</div>
