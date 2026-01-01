import { Routes } from '@angular/router';
import { Login } from './modules/auth/login/login';
import { UserManagement } from './modules/management/user-management/user-management';
import { authGuard } from './core/guards/authguard/auth-guard';
import { ResetPassord } from './modules/auth/reset-password/reset-password/reset-password';

export const routes: Routes = [
    {
        path: '',
        redirectTo: 'login',
        pathMatch: 'full'
    },
    {
        path: 'login',
        component: Login
    },
    {
        path: 'user-management',
        component: UserManagement,
        canActivate: [authGuard]
    },
    {
        path: 'reset-password',
        component: ResetPassord
    },
    {
        path: '**',
        redirectTo: 'login'
    }
];
