import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/assignments').then((m) => m.AssignmentsPage), title: 'Affectations' },
  { path: 'voitures', loadComponent: () => import('./pages/vehicles').then((m) => m.VehiclesPage), title: 'Voitures' },
  { path: 'chauffeurs', loadComponent: () => import('./pages/drivers').then((m) => m.DriversPage), title: 'Chauffeurs' },
  { path: 'personnel', loadComponent: () => import('./pages/persons').then((m) => m.PersonsPage), title: 'Personnel' },
  { path: 'back-office', loadComponent: () => import('./pages/back-office').then((m) => m.BackOfficePage), title: 'Back-office' },
  { path: '**', redirectTo: '' },
];
