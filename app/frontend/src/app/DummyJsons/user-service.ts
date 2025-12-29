import { Injectable } from '@angular/core';
import { User } from '../modules/management/user-management/user-management';

@Injectable({
    providedIn: 'root'
})
export class UserService {

    private getUsersData(): User[] {
        return [
            {
                id: 1,
                username: 'kanha02',
                email: 'kanha@cyberalcon.com',
                firstName: 'Kanha',
                lastName: 'Routa',
                roles: 'ADMIN',
                userType: 'INTERNAL',
                clientId: null,
                createdBy: 0,
                isActive: true,
                isLocked: false,
                lastLoginAt: '2025-12-24T14:40:10',
                createdAt: '2025-12-09T08:12:26',
                updatedAt: '2025-12-23T19:14:21'
            },
            {
                id: 2,
                username: 'amit18',
                email: 'amit@cyberalcon.com',
                firstName: 'Amit',
                lastName: 'Kumar',
                roles: 'ADMIN',
                userType: 'INTERNAL',
                clientId: null,
                createdBy: 0,
                isActive: true,
                isLocked: false,
                lastLoginAt: null,
                createdAt: '2025-12-09T08:12:26',
                updatedAt: '2025-12-23T19:14:21'
            },
            {
                id: 3,
                username: 'reshma85',
                email: 'reshma@cyberalcon.com',
                firstName: 'Reshma',
                lastName: '',
                roles: 'USER',
                userType: 'INTERNAL',
                clientId: null,
                createdBy: 1,
                isActive: true,
                isLocked: false,
                lastLoginAt: null,
                createdAt: '2025-12-09T08:12:26',
                updatedAt: '2025-12-23T19:14:21'
            },

            // ---------- DUMMY USERS ----------
            ...Array.from({ length: 27 }, (_, i) => ({
                id: i + 4,
                username: `user${i + 4}`,
                email: `user${i + 4}@example.com`,
                firstName: `User`,
                lastName: `${i + 4}`,
                roles: i % 5 === 0 ? 'ADMIN' : 'USER',
                userType: i % 2 === 0 ? 'INTERNAL' : 'EXTERNAL',
                clientId: i % 2 === 0 ? null : 100 + i,
                createdBy: 1,
                isActive: i % 7 !== 0,
                isLocked: i % 10 === 0,
                lastLoginAt: '2025-12-20T10:30:00',
                createdAt: '2025-12-01T09:00:00',
                updatedAt: '2025-12-22T18:00:00'
            }))
        ];
    }

    getUsers(): Promise<User[]> {
        return Promise.resolve(this.getUsersData());
    }

    getUsersSmall(): Promise<User[]> {
        return Promise.resolve(this.getUsersData().slice(0, 10));
    }

    getUsersMini(): Promise<User[]> {
        return Promise.resolve(this.getUsersData().slice(0, 5));
    }
}
