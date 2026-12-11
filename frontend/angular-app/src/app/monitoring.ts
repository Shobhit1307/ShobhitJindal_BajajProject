import { Component } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Screen } from './api';

interface MonitoringSnapshot {
  checkedAt: string;
  prometheus: {
    reachable: boolean;
    targets: { service: string; status: string; lastScrape: string | null }[];
  };
  grafana: string;
}

@Component({
  imports: [DatePipe],
  template: `
    <small>ADMIN / PROFILE</small>
    <h1>Admin profile</h1>
    <p>Check service availability and open the operations dashboard.</p>
    <div class="actions">
      <button (click)="refresh()" [disabled]="busy">Refresh status</button>
      @if (data; as s) {
        <span>Checked {{ s.checkedAt | date: 'mediumTime' }} (local time)</span>
      }
    </div>
    <p role="status">{{ busy ? 'Checking monitoring services…' : '' }}</p>
    <p role="alert">{{ error }}</p>
    @if (data; as s) {
      <div class="cards">
        <article>
          <small>PROMETHEUS</small>
          <h2>
            {{
              s.prometheus.reachable
                ? upCount + ' of ' + s.prometheus.targets.length + ' targets up'
                : 'Unavailable'
            }}
          </h2>
          <p>
            Prometheus checks each Spring service every ten seconds. A scrape older than 45 seconds
            is stale.
          </p>
        </article>
        <article>
          <small>GRAFANA</small>
          <h2>{{ s.grafana === 'UP' ? 'Available' : label(s.grafana) }}</h2>
          <p>
            Grafana’s health check covers its server and database. Open the dashboard for traffic,
            latency and errors.
          </p>
          <a [href]="dashboard" target="_blank" rel="noopener noreferrer"
            >Open Grafana dashboard ↗</a
          >
          <p>Use your separate Grafana administrator login.</p>
        </article>
      </div>
      @if (s.prometheus.reachable) {
        <h2>Prometheus scrape targets</h2>
        <div class="tablebox">
          <table>
            <thead>
              <tr>
                <th>Service</th>
                <th>Status</th>
                <th>Last scrape (local time)</th>
              </tr>
            </thead>
            <tbody>
              @for (t of s.prometheus.targets; track t.service) {
                <tr>
                  <td>{{ t.service }}</td>
                  <td>
                    <span class="badge" [class.attention]="t.status !== 'UP'">{{ t.status }}</span>
                  </td>
                  <td>
                    {{ t.lastScrape ? (t.lastScrape | date: 'mediumTime') : 'No scrape recorded' }}
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @else {
        <p>Target status is unknown. Check Prometheus and refresh to try again.</p>
      }
    }
  `,
})
export class AdminProfile extends Screen {
  data?: MonitoringSnapshot;
  dashboard = new URL(
    '/d/loanflow/loanflow-operations',
    location.origin.replace(/:\d+$/, '') + ':3000',
  ).href;
  get upCount() {
    return this.data?.prometheus.targets.filter((t) => t.status === 'UP').length ?? 0;
  }
  ngOnInit() {
    this.refresh();
  }
  refresh() {
    if (this.busy) return;
    this.data = undefined;
    this.run(this.api.get<MonitoringSnapshot>('/admin/monitoring'), (s) => (this.data = s));
  }
}
