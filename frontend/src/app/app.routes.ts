import { Routes } from '@angular/router';

// loadComponent = lazy loading: o código de cada página só é baixado quando você entra nela.
export const routes: Routes = [
  {
    path: '',
    title: 'Radar Clássicos',
    loadComponent: () => import('./anuncios/painel/painel').then((m) => m.Painel),
  },
  {
    path: 'como-funciona',
    title: 'Como funciona · Radar Clássicos',
    loadComponent: () => import('./como-funciona/como-funciona').then((m) => m.ComoFunciona),
  },
  { path: '**', redirectTo: '' },
];
