import { Routes } from '@angular/router';
import { Login } from './modules/auth/login/login';
import { UserManagement } from './modules/management/user-management/user-management';
import { authGuard } from './core/guards/authguard/auth-guard';
import { Register } from './modules/auth/register/register';
import { Unauthorized } from './shared/components/unauthorized/unauthorized';
import { ResetPasswordComponent } from './modules/auth/reset-password/reset-password/reset-password';
import { Layout } from './shared/components/layout/layout/layout';
import { ClientManagement } from './modules/management/client-management/client-management/client-management';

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
        path: 'layout',
        component: Layout,
        children: [
            {
                path: '',
                redirectTo: 'user-management',
                pathMatch: 'full'
            },
            {
                path: 'user-management',
                component: UserManagement,
                canActivate: [authGuard],
                data: { role: 'ADMIN' }
            },
            {
                path: 'client-management',
                component: ClientManagement,
                canActivate: [authGuard],
                data: { role: 'CLIENT' }
            }
        ],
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
