import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  user: any;
  stats = { users: 0, tenants: 0, active: 0 };

  constructor(public authService: AuthService, private http: HttpClient) {}

  ngOnInit() {
    this.user = this.authService.currentUser;
    this.http.get<any[]>('http://localhost:8081/api/admin/tenants').subscribe({
      next: (tenants) => this.stats.tenants = tenants.length,
      error: () => {}
    });
  }
}
