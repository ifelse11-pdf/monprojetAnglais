<script>
  import { auth } from '../lib/auth.svelte.js';
  import { navigate } from '../lib/router.svelte.js';

  const initials = $derived(
    (auth.user?.displayName ?? '')
      .split(' ')
      .map((part) => part[0])
      .join('')
      .slice(0, 2)
      .toUpperCase(),
  );

  function logout() {
    auth.logout();
    navigate('/');
  }
</script>

<header class="topbar">
  <a href="#/" class="brand mobile-only">
    <span class="brand-mark" style="width: 36px; height: 36px; font-size: 15px; border-radius: 12px">D</span>
    <span class="brand-name" style="font-size: 16px">Darija Diali</span>
  </a>

  <div class="desktop-greeting">
    <p style="font-size: 14px; font-weight: 800">
      {auth.user ? `Salam, ${auth.user.displayName}` : 'Salam !'}
    </p>
    <p class="muted" style="font-size: 12px">Prêt pour quelques mots de plus ?</p>
  </div>

  <div class="row">
    {#if auth.user}
      {#if auth.isAdmin}
        <a href="#/admin" class="btn btn-outline btn-sm hide-sm">Gérer les cours</a>
      {/if}
      <button class="btn btn-outline btn-sm" onclick={logout}>Déconnexion</button>
      <span class="avatar" title={auth.user.email}>{initials}</span>
    {:else}
      <a href="#/connexion" class="btn btn-outline btn-sm">Connexion</a>
      <a href="#/inscription" class="btn btn-sm">Créer un compte</a>
    {/if}
  </div>
</header>

<style>
  .desktop-greeting { display: none; }
  @media (min-width: 1024px) {
    .desktop-greeting { display: block; }
  }
</style>
