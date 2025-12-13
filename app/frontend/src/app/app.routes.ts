import { Routes } from '@angular/router';
import { Login } from './modules/auth/login/login';
import { UserManagement } from './modules/management/user-management/user-management';
import { authGuard } from './core/guards/authguard/auth-guard';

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
        canActivate: [authGuard],
        data: { roles: ['USER'] }
    },
    {
        path: '**',
        redirectTo: 'login'
    }
];
