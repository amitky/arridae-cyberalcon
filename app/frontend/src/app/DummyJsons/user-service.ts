import { Injectable } from '@angular/core';
import { UserResponse } from '../modules/management/user-management/user-management';

@Injectable({
    providedIn: 'root'
})
export class UserService {

    private getUsersData(): UserResponse[] {
        return [
            {
                id: 1,
                username: 'kanha02',
                email: 'kanha@cyberalcon.com',
                userType: 'INTERNAL',
                clientName: 'CyberAlconTechLtd',
                active: true,
                createdAt: '2025-12-09T08:12:26'
            },
            {
                id: 2,
                username: 'amit18',
                email: 'amit@cyberalcon.com',
                userType: 'INTERNAL',
                clientName: 'CyberAlconTechLtd',
                active: true,
                createdAt: '2025-12-09T08:12:26'
            },
            {
                id: 3,
                username: 'reshma85',
                email: 'reshma@cyberalcon.com',
                userType: 'INTERNAL',
                clientName: 'CyberAlconTechLtd',
                active: true,
                createdAt: '2025-12-09T08:12:26'
            },

            // ---------- DUMMY USERS ----------
            ...Array.from({ length: 27 }, (_, i): UserResponse => ({
                id: i + 4,
                username: `user${i + 4}`,
                email: `user${i + 4}@example.com`,
                userType: i % 2 === 0 ? 'INTERNAL' : 'EXTERNAL',
                clientName:
                    i % 2 === 0
                        ? 'CyberAlconTechLtd'
                        : `GlobalEnterpriseCl${100 + i}`.slice(0, 20),
                active: i % 7 !== 0,
                createdAt: '2025-12-01T09:00:00'
            }))
        ];



    }

    getUsers(): Promise<UserResponse[]> {
        return Promise.resolve(this.getUsersData());
    }

    getUsersSmall(): Promise<UserResponse[]> {
        return Promise.resolve(this.getUsersData().slice(0, 10));
    }

    getUsersMini(): Promise<UserResponse[]> {
        return Promise.resolve(this.getUsersData().slice(0, 5));
    }
}
