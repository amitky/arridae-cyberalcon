import { Routes } from '@angular/router';
import { Login } from './modules/auth/login/login';
import { UserManagement } from './modules/management/user-management/user-management';
import { authGuard } from './core/guards/authguard/auth-guard';
import { Register } from './modules/auth/register/register';
import { Unauthorized } from './shared/components/unauthorized/unauthorized';
import { ResetPasswordComponent } from './modules/auth/reset-password/reset-password/reset-password';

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
        component: ResetPasswordComponent,
    },
    {
        path: 'home',
        component: Register,
    },
    {
        path: 'unauthorized',
        component: Unauthorized
    },
    {
        path: '**',
        redirectTo: 'login'
    }
];
