import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, ClientSubscriptionResponse } from '../client-management/subscription/subscription/subscription';
import { ClientResoponse, CreateClientRequest } from '../client-management/client-management/client-management';

@Injectable({
  providedIn: 'root',
})
export class ManagementService {





  baseUrl: string = 'http://localhost:8080/api';


  constructor(private http: HttpClient) {

  }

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
    return this.http.get(`${this.baseUrl}/clients`);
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

  getAllClients(
    page: number,
    size: number,
    search?: string,
    status?: boolean,
  ): Observable<any> {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (search) {
      params = params.set('search', search);
    }

    if (status != null) {
      params = params.set('status', status);
    }

    return this.http.get(`${this.baseUrl}/clients/getAllClients`, { params });
  }

  deleteClient(clientId: number): Observable<any> {
    return this.http.put(
      `${this.baseUrl}/clients/deactivate/${clientId}`, null
    );
  }

  reactivateClient(clientId: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/clients/activate/${clientId}`, null);
  }





  getClientSubscriptions(): Observable<ApiResponse<ClientSubscriptionResponse[]>> {
    return this.http.get<ApiResponse<ClientSubscriptionResponse[]>>(
      `${this.baseUrl}/client/subscription/dashboard`
    );
  }


  fetchExternalUrl(
    subSubscriptionId: number,
    subscriptionCode: string,
    subSubscriptionCode: string
  ): Observable<any> {

    const payload = {
      subSubscriptionId,
      subscriptionCode,
      subSubscriptionCode
    };

    return this.http.post<any>(
      `${this.baseUrl}/client/sub-subscriptions/external-url`,
      payload
    );
  }

  getAllSubscription(): Observable<any> {
    return this.http.get(`${this.baseUrl}/admin/subscriptions`);
  }


  createClient(request: CreateClientRequest): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/clients`,
      request
    );
  }


}