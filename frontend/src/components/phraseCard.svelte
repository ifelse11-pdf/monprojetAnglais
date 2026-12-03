<script>
  import { speak, speechSupported } from '../lib/speech.js';

  let { phrase, hideFrench = false } = $props();
  let revealed = $state(false);

  const blurred = $derived(hideFrench && !revealed);
</script>

<article class="phrase">
  <div class="row between" style="align-items: flex-start">
    <div>
      {#if phrase.arabic}
        <p class="phrase-ar ar">{phrase.arabic}</p>
      {/if}
      <p class="phrase-darija">{phrase.darija}</p>
      <p class="phrase-phon">[{phrase.phonetic}]</p>
    </div>
    {#if speechSupported}
      <button
        class="icon-btn"
        type="button"
        aria-label={`Écouter : ${phrase.darija}`}
        onclick={() => speak(phrase.arabic || phrase.darija)}
      >
        SON
      </button>
    {/if}
  </div>

  <button
    type="button"
    class="phrase-fr"
    class:blurred
    style="text-align: left; background: none; border-left: 0; border-right: 0; border-bottom: 0; width: 100%"
    onclick={() => (revealed = !revealed)}
    title={hideFrench ? 'Cliquer pour afficher ou masquer' : undefined}
  >
    {phrase.french}
  </button>
</article>
