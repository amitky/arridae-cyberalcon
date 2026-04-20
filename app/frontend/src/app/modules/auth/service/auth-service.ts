import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class AuthService {

  private baseUrl: string = environment.baseUrl + 'auth';

  constructor(private http: HttpClient) { }

  login(params: { username: string; password: string; }) {
    return this.http.post(`${this.baseUrl}/login`, params);
  }

  resetPassword(
    payload: { oldPassword: string; newPassword: string }
  ): Observable<any> {

    const username = localStorage.getItem('username') || '';

    const headers = new HttpHeaders({
      'X-Username': username
    });

    return this.http.post(
      `${this.baseUrl}/change-password`,
      payload,
      { headers }
    );
  }

  resetPasswordWithToken(arg0: { token: string | null; oldPassword: string; newPassword: string; }) {
    const { token, oldPassword, newPassword } = arg0;
    return this.http.post(
      `http://localhost:8080/api/password/reset/confirm`,
      { oldPassword, newPassword, token },

    );
  }


}
