<script>
  import { router } from '../lib/router.svelte.js';
  import { auth } from '../lib/auth.svelte.js';

  const base = [
    { to: '/', label: 'Accueil', icon: 'A' },
    { to: '/lecons', label: 'Leçons', icon: 'L' },
    { to: '/revision', label: 'Révision', icon: 'R' },
    { to: '/progression', label: 'Progrès', icon: 'P' },
  ];

  const links = $derived(auth.isAdmin ? [...base, { to: '/admin', label: 'Admin', icon: '★' }] : base);
  const isActive = (to) => (to === '/' ? router.path === '/' : router.path.startsWith(to));
</script>

<aside class="sidebar">
  <a href="#/" class="brand" style="padding: 0 8px">
    <span class="brand-mark">D</span>
    <span>
      <span class="brand-name">Darija Diali</span>
      <span class="brand-tag">Parle marocain</span>
    </span>
  </a>

  <nav class="side-nav" aria-label="Navigation principale">
    {#each links as link}
      <a href={'#' + link.to} class:active={isActive(link.to)} aria-current={isActive(link.to) ? 'page' : undefined}>
        <span class="side-icon">{link.icon}</span>
        {link.label}
      </a>
    {/each}
  </nav>

  <div style="margin-top: auto; border-radius: 26px; background: var(--yellow); padding: 20px;">
    <p class="ar" style="font-size: 26px; color: var(--green); direction: ltr;">مرحبا بيك</p>
    <p style="margin-top: 6px; font-size: 12px; font-weight: 700; color: #715813;">
      « Merhba bik » : bienvenue !
    </p>
  </div>
</aside>

<nav class="bottom-nav" aria-label="Navigation mobile">
  {#each links as link}
    <a href={'#' + link.to} class:active={isActive(link.to)}>{link.label}</a>
  {/each}
</nav>
