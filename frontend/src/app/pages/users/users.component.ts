import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-users',
  templateUrl: './users.component.html'
})
export class UsersComponent implements OnInit {
  users: any[] = [];
  loading = true;
  error = '';

  constructor(public authService: AuthService, private http: HttpClient) {}

  ngOnInit() {
    const tenantId = this.authService.currentUser?.tenantId;
    this.http.get<any[]>(`http://localhost:8081/api/tenant/${tenantId}/users`).subscribe({
      next: (u) => { this.users = u; this.loading = false; },
      error: (e) => { this.error = 'Access denied or error loading users'; this.loading = false; }
    });
  }

  updateRole(userId: string, role: string) {
    this.http.patch(`http://localhost:8081/api/admin/users/${userId}/role`, { role }).subscribe({
      next: () => this.ngOnInit(),
      error: () => alert('Failed to update role')
    });
  }
}
