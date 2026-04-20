import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export enum LogLevel {
  TRACE = 'TRACE',
  DEBUG = 'DEBUG',
  INFO = 'INFO',
  WARN = 'WARN',
  ERROR = 'ERROR'
}

@Injectable({
  providedIn: 'root'
})
export class LoggerService {

  private apiUrl: string = environment.baseUrl + 'logs'; //create backend endpoint to store logs


  public currentModule: string = '';
  public currentAction: string = '';


  constructor(private http: HttpClient) { }

  private getUsername(): string {
    return localStorage.getItem('username') || 'Guest';
  }

  log(level: LogLevel, message: string, data?: any): void {

    console.log(`[${level}] ${message}`, data || '');

    const logEntry = {
      timestamp: new Date(),
      level,
      message,
      data,
      username: this.getUsername(),
      module: this.currentModule,
      action: this.currentAction
    };

    this.http.post(this.apiUrl, logEntry).subscribe();
  }

  trace(msg: string, data?: any) { this.log(LogLevel.TRACE, msg, data); }
  debug(msg: string, data?: any) { this.log(LogLevel.DEBUG, msg, data); }
  info(msg: string, data?: any) { this.log(LogLevel.INFO, msg, data); }
  warn(msg: string, data?: any) { this.log(LogLevel.WARN, msg, data); }
  error(msg: string, data?: any) { this.log(LogLevel.ERROR, msg, data); }
}
