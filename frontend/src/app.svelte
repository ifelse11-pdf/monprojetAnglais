<script>
  import { onMount } from 'svelte';
  import { router, resolve } from './lib/router.svelte.js';
  import { auth } from './lib/auth.svelte.js';
  import NavBar from './components/navBar.svelte';
  import TopBar from './components/topBar.svelte';

  import HomePage from './pages/homePage.svelte';
  import LessonsPage from './pages/lessonsPage.svelte';
  import LessonPage from './pages/lessonPage.svelte';
  import ReviewPage from './pages/reviewPage.svelte';
  import ProgressPage from './pages/progressPage.svelte';
  import AuthPage from './pages/authPage.svelte';
  import AdminPage from './pages/adminPage.svelte';
  import AdminLessonPage from './pages/adminLessonPage.svelte';
  import NotFoundPage from './pages/notFoundPage.svelte';

  // L'ordre compte : '/admin/nouvelle' doit passer avant '/admin/:id'.
  const routes = [
    { pattern: '/', component: HomePage },
    { pattern: '/lecons', component: LessonsPage },
    { pattern: '/lecons/:slug', component: LessonPage },
    { pattern: '/revision', component: ReviewPage },
    { pattern: '/progression', component: ProgressPage },
    { pattern: '/connexion', component: AuthPage, props: { mode: 'login' } },
    { pattern: '/inscription', component: AuthPage, props: { mode: 'register' } },
    { pattern: '/admin', component: AdminPage },
    { pattern: '/admin/nouvelle', component: AdminLessonPage },
    { pattern: '/admin/:id', component: AdminLessonPage },
  ];

  const current = $derived(resolve(routes, router.path));
  const Page = $derived(current?.route.component ?? NotFoundPage);

  onMount(() => auth.init());
</script>

<a class="skip" href="#contenu">Aller au contenu</a>
<NavBar />
<div class="main-col">
  <TopBar />
  <main id="contenu" class="page">
    {#if !auth.ready}
      <div class="spinner" role="status" aria-label="Chargement"></div>
    {:else}
      {#key router.path}
        <Page params={current?.params ?? {}} {...current?.route.props ?? {}} />
      {/key}
    {/if}
  </main>
</div>

<style>
  .skip {
    position: fixed; top: 8px; left: 8px; z-index: 100; padding: 8px 12px;
    background: #111827; color: #fff; border-radius: 6px; transform: translateY(-200%);
  }
  .skip:focus { transform: none; }
</style>
