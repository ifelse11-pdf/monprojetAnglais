<script>
  import { auth } from '../lib/auth.svelte.js';
  import { navigate } from '../lib/router.svelte.js';

  let { mode = 'login' } = $props();

  let displayName = $state('');
  let email = $state('');
  let password = $state('');
  let error = $state('');
  let loading = $state(false);

  const isRegister = $derived(mode === 'register');

  async function submit(event) {
    event.preventDefault();
    loading = true;
    error = '';
    try {
      if (isRegister) await auth.register(displayName, email, password);
      else await auth.login(email, password);
      navigate('/');
    } catch (e) {
      error = e.message;
    } finally {
      loading = false;
    }
  }
</script>

<div class="card" style="max-width: 440px; margin: 20px auto">
  <p class="eyebrow">{isRegister ? 'Bienvenue' : 'Content de te revoir'}</p>
  <h1 class="title-lg" style="margin-top: 8px">{isRegister ? 'Créer un compte' : 'Connexion'}</h1>

  <form class="grid mt-3" onsubmit={submit}>
    {#if isRegister}
      <label class="field">
        Prénom ou pseudo
        <input type="text" bind:value={displayName} autocomplete="nickname" required maxlength="60" />
      </label>
    {/if}
    <label class="field">
      Email
      <input type="email" bind:value={email} autocomplete="email" required />
    </label>
    <label class="field">
      Mot de passe {isRegister ? '(8 caractères minimum)' : ''}
      <input
        type="password"
        bind:value={password}
        autocomplete={isRegister ? 'new-password' : 'current-password'}
        required
        minlength={isRegister ? 8 : undefined}
      />
    </label>

    {#if error}<p class="alert alert-error" role="alert">{error}</p>{/if}

    <button class="btn" type="submit" disabled={loading}>
      {loading ? 'Patiente…' : isRegister ? 'Créer mon compte' : 'Me connecter'}
    </button>
  </form>

  <p class="muted mt-2" style="font-size: 14px">
    {#if isRegister}
      Déjà inscrit ? <a href="#/connexion" style="color: var(--green); font-weight: 800">Connexion</a>
    {:else}
      Pas encore de compte ? <a href="#/inscription" style="color: var(--green); font-weight: 800">Inscription</a>
    {/if}
  </p>
</div>
