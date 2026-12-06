import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { OverviewComponent } from './pages/overview.component';
import { CustomersComponent } from './pages/customers.component';
import { InventoryComponent } from './pages/inventory.component';
import { OrdersComponent } from './pages/orders.component';

export const appRoutes: Routes = [
  { path: '', component: OverviewComponent, canActivate: [authGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [authGuard] },
  { path: 'inventory', component: InventoryComponent, canActivate: [authGuard] },
  { path: 'orders', component: OrdersComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' }
];
