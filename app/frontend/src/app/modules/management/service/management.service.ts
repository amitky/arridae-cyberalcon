import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { UserResponse } from '../user-management/user-management';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ManagementService {

  baseUrl: string = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  getAllUsers(page: number, size: number, searchEmail: string): Observable<any> {
    return this.http.get(`${this.baseUrl}/users?page=${page}&size=${size}&search=${searchEmail}`);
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



}
