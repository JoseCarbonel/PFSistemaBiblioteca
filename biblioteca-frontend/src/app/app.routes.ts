import { Routes } from '@angular/router';
import { Catalogo } from './catalogo/catalogo';
import { PrestamoNuevo } from './prestamo-nuevo/prestamo-nuevo';
import { PrestamoGestion } from './prestamo-gestion/prestamo-gestion';
import { Reservas } from './reservas/reservas';

export const routes: Routes = [
  { path: '', redirectTo: 'catalogo', pathMatch: 'full' },
  { path: 'catalogo', component: Catalogo, title: 'Catálogo' },
  { path: 'prestamo', component: PrestamoNuevo, title: 'Solicitar préstamo' },
  { path: 'mis-prestamos', component: PrestamoGestion, title: 'Mis préstamos' },
  { path: 'reservas', component: Reservas, title: 'Reservas' },
  { path: '**', redirectTo: 'catalogo' }
];