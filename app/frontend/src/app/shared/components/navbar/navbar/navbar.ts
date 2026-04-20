import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Component } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from "@angular/router";
import { environment } from '../../../../../environments/environment';

@Component({
  selector: 'app-navbar',
  imports: [RouterLinkActive, RouterLink],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss',
})
export class Navbar {

  constructor(private router: Router, private http: HttpClient) { }

  isClientUser(): boolean {
    return localStorage.getItem('user_role') === 'CLIENT_USER';
  }
  isAdmin(): boolean {
    return localStorage.getItem('user_role') === 'ADMIN';
  }

  logout(): void {
    const token = localStorage.getItem('jwtToken');

    const headers = new HttpHeaders({
      Authorization: token ? `Bearer ${token}` : ''
    });

    this.http.post(`${environment.baseUrl}auth/logout`, {}, { headers }).subscribe({
      next: (res: any) => {
        localStorage.clear();
        sessionStorage.clear();
        this.router.navigate(['/login']);
      },
      error: (err: any) => {
        console.error('Logout failed:', err);
        localStorage.clear();
        sessionStorage.clear();
        this.router.navigate(['/login']);
      }
    });
  }



}
