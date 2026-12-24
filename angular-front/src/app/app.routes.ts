import { Routes } from '@angular/router';
import {Accounts} from './accounts/accounts';
import {BotUi} from './bot-ui/bot-ui';

import { roleGuard } from './guards/role-guard';

export const routes: Routes = [
  {path : "accounts", component : Accounts},
  {path : "bot", component : BotUi},
  { path: 'credit', canActivate: [roleGuard('CLIENT')], loadComponent: () => import('./credit/credit').then(m => m.Credit) },
  { path: 'advisor', canActivate: [roleGuard('CONSEILLER')], loadComponent: () => import('./advisor/advisor').then(m => m.Advisor) },
  { path: 'notifications', canActivate: [roleGuard('CLIENT')], loadComponent: () => import('./notifications/notifications').then(m => m.Notifications) },
  { path: 'access-denied', redirectTo: 'accounts' },
  { path: 'telegram', canActivate: [roleGuard('CLIENT')], loadComponent: () => import('./telegram/telegram').then(m => m.Telegram) }
];
