<script>
  import { levelLabel, categoryLabel } from '../lib/constants.js';

  let { lesson, status = null, index = 0, dark = false } = $props();
</script>

<a href={'#/lecons/' + lesson.slug} class="lesson-card" class:dark>
  <div class="row between" style="align-items: flex-start">
    <span class="lesson-num">{String(index + 1).padStart(2, '0')}</span>
    <span class="badge">{lesson.duration} min</span>
  </div>

  <p class="eyebrow" style="margin-top: 26px; color: inherit; opacity: .6">{categoryLabel(lesson.category)}</p>
  <h3 class="title-md" style="margin-top: 6px">{lesson.title}</h3>
  <p style="margin-top: 8px; font-size: 14px; line-height: 1.45; opacity: .72; min-height: 40px">{lesson.description}</p>

  <div class="row wrap" style="margin-top: 16px; gap: 8px">
    <span class="badge">{levelLabel(lesson.level)}</span>
    <span class="badge">{lesson.phraseCount} phrases</span>
    {#if status?.completed}
      <span class="badge badge-ok">Validée · {status.bestPercent}%</span>
    {:else if status?.attempts}
      <span class="badge">Meilleur : {status.bestPercent}%</span>
    {/if}
  </div>
</a>
