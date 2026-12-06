import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api/api.service';
import { Customer } from '../core/api/models';
import { AuthService } from '../core/auth/auth.service';

@Component({ standalone: true, imports: [CommonModule, ReactiveFormsModule], template: `
<section class="page-heading"><div><p class="eyebrow">RELATION CLIENT</p><h1>Clients</h1><p class="muted">Consultez le répertoire et ajoutez un client.</p></div></section>
<div class="content-grid"><section class="card form-card"><h2>Nouveau client</h2><form [formGroup]="form" (ngSubmit)="create()"><label>Nom<input formControlName="name" placeholder="Nom complet"></label><label>Email<input type="email" formControlName="email" placeholder="nom@exemple.fr"></label><label>Adresse<input formControlName="address" placeholder="Adresse de livraison"></label><label>Téléphone<input formControlName="phone" placeholder="+33 …"></label><button class="button primary" [disabled]="form.invalid || !auth.isAdmin() || busy()">Créer le client</button>@if (!auth.isAdmin()) { <small class="muted">Le rôle ADMIN est requis pour créer.</small> }</form></section>
<section class="card table-card"><div class="section-title"><h2>Répertoire</h2><button class="button ghost" (click)="load()">Actualiser</button></div>@if (error()) { <p class="error">{{ error() }}</p> }<div class="table-wrap"><table><thead><tr><th>Client</th><th>Email</th><th>Adresse</th><th>Téléphone</th></tr></thead><tbody>@for (c of customers(); track c.id) { <tr><td><strong>{{ c.name }}</strong><small class="id">{{ c.id }}</small></td><td>{{ c.email }}</td><td>{{ c.address }}</td><td>{{ c.phone }}</td></tr> } @empty { <tr><td colspan="4" class="empty">Aucun client pour le moment.</td></tr> }</tbody></table></div></section></div>
` })
export class CustomersComponent implements OnInit {
  private readonly api = inject(ApiService); private readonly fb = inject(FormBuilder); readonly auth = inject(AuthService);
  readonly customers = signal<Customer[]>([]); readonly error = signal(''); readonly busy = signal(false);
  readonly form = this.fb.nonNullable.group({ name: ['', Validators.required], address: ['', Validators.required], email: ['', [Validators.required, Validators.email]], phone: ['', Validators.required] });
  ngOnInit(): void { this.load(); }
  load(): void { this.api.customers().subscribe({ next: page => { this.customers.set(page.content); this.error.set(''); }, error: e => this.showError(e) }); }
  create(): void { if (this.form.invalid || !this.auth.isAdmin()) return; this.busy.set(true); this.api.createCustomer(this.form.getRawValue()).subscribe({ next: () => { this.form.reset(); this.load(); this.busy.set(false); }, error: e => { this.showError(e); this.busy.set(false); } }); }
  private showError(e: HttpErrorResponse): void { this.error.set(e.error?.message ?? 'La requête a échoué. Vérifiez la Gateway et vos droits.'); }
}
