import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { UserResponse } from '../user-management/user-management';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ManagementService {

  baseUrl: string = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  getAllUsers(
    page: number,
    size: number,
    search?: string,
    userType?: string,
    status?: boolean,
    clientId?: number
  ): Observable<any> {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (search) {
      params = params.set('search', search);
    }

    if (userType) {
      params = params.set('userType', userType);
    }

    if (status !== undefined) {
      params = params.set('status', status);
    }

    if (clientId) {
      params = params.set('clientId', clientId);
    }

    return this.http.get(`${this.baseUrl}/users`, { params });
  }


  createUser(userData: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/users`, userData);
  }

  getClients(): Observable<any> {
    return this.http.get(`${this.baseUrl}/clients/search`);
  }

  deleteUser(id: number): Observable<any> {
    return this.http.delete(
      `${this.baseUrl}/users/${id}`
    );
  }

  reactivateUser(userId: number): Observable<any> {
    const headers = new HttpHeaders({
      'X-Username': localStorage.getItem('username') || '',
    });

    return this.http.put(
      `${this.baseUrl}/users/${userId}/reactivate`,
      {},
      { headers }
    );
  }


  resetPassword(userId: number): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/password/reset-password/${userId}`,
      {}
    );
  }




}
