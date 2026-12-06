import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ApiService } from '../core/api/api.service';
import { OrderWindowStats } from '../core/api/models';

@Component({ standalone: true, imports: [CommonModule], template: `
<section class="page-heading"><div><p class="eyebrow">PILOTAGE EN DIRECT</p><h1>Vue d'ensemble</h1><p class="muted">Activité des commandes, actualisée par fenêtres de 5 secondes.</p></div><span class="live"><i></i> Temps réel</span></section>
<section class="stats"><article class="card metric"><span>Commandes récentes</span><strong>{{ count() }}</strong><small>sur les fenêtres visibles</small></article><article class="card metric"><span>Montant total</span><strong>{{ total() | currency:'EUR':'symbol':'1.2-2':'fr-FR' }}</strong><small>sur les fenêtres visibles</small></article><article class="card metric"><span>Fenêtre</span><strong>5 s</strong><small>agrégation Kafka Streams</small></article></section>
<section class="card chart-card"><div class="section-title"><div><h2>Commandes par fenêtre</h2><p class="muted">Les dernières agrégations reçues de Kafka</p></div></div>
@if (windows().length) { <div class="chart">@for (item of windows(); track item.windowStart) { <div class="bar-column"><span class="bar-value">{{ item.orderCount }}</span><div class="bar" [style.height.%]="height(item.orderCount)"></div><span class="bar-label">{{ item.windowStart | date:'HH:mm:ss' }}</span></div> }</div> } @else { <div class="empty">Les fenêtres apparaîtront à la réception des premières commandes.</div> }</section>
`, })
export class OverviewComponent implements OnInit, OnDestroy {
  private readonly api = inject(ApiService);
  readonly windows = signal<OrderWindowStats[]>([]); private stream?: AbortController;
  readonly count = () => this.windows().reduce((sum, item) => sum + item.orderCount, 0);
  readonly total = () => this.windows().reduce((sum, item) => sum + item.totalAmount, 0);
  ngOnInit(): void { this.api.windows().subscribe({ next: items => this.windows.set(items.slice(-12)), error: () => undefined });
    this.stream = this.api.subscribeOrderWindows(item => this.windows.update(items => [...items.filter(old => old.windowStart !== item.windowStart), item].slice(-12))); }
  ngOnDestroy(): void { this.stream?.abort(); }
  height(count: number): number { const max = Math.max(1, ...this.windows().map(item => item.orderCount)); return Math.max(8, count / max * 100); }
}
