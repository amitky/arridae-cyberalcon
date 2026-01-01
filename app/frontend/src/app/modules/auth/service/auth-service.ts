import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {


  baseUrl: String = "http://localhost:8080/api/auth";

  constructor(private http: HttpClient) { }

  login(params: { username: string; password: string; }) {
    return this.http.post(`${this.baseUrl}/login`, params);
  }

  resetPassword(
    payload: { oldPassword: string; newPassword: string },
    username: string
  ): Observable<any> {

    const headers = new HttpHeaders({
      'X-Username': username
    });

    return this.http.post(
      `${this.baseUrl}/change-password`,
      payload,
      { headers }
    );
  }


}
