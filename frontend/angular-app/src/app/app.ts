import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { SessionStore } from './api';
@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
})
export class App {
  auth = inject(SessionStore);
  router = inject(Router);
  logout() {
    this.auth.clear();
    this.router.navigateByUrl('/');
  }
}
