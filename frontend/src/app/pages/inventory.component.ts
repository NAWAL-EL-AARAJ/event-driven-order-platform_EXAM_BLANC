import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api/api.service';
import { Category, Product } from '../core/api/models';
import { AuthService } from '../core/auth/auth.service';

@Component({ standalone: true, imports: [CommonModule, ReactiveFormsModule], template: `
<section class="page-heading"><div><p class="eyebrow">CATALOGUE</p><h1>Catégories & produits</h1><p class="muted">Suivez le stock et les disponibilités de votre catalogue.</p></div></section>
<div class="content-grid"><section class="card form-card"><h2>Nouvelle catégorie</h2><form [formGroup]="categoryForm" (ngSubmit)="createCategory()"><label>Nom<input formControlName="name"></label><label>Description<textarea formControlName="description" rows="2"></textarea></label><button class="button primary" [disabled]="categoryForm.invalid || !auth.isAdmin()">Créer la catégorie</button></form><hr><h2>Nouveau produit</h2><form [formGroup]="productForm" (ngSubmit)="createProduct()"><label>Nom<input formControlName="name"></label><div class="form-row"><label>Prix (€)<input type="number" min="0.01" step="0.01" formControlName="price"></label><label>Stock initial<input type="number" min="0" formControlName="stock"></label></div><label>Catégorie<select formControlName="categoryId"><option value="">Choisir une catégorie</option>@for (c of categories(); track c.id) { <option [value]="c.id">{{ c.name }}</option> }</select></label><button class="button primary" [disabled]="productForm.invalid || !auth.isAdmin()">Créer le produit</button>@if (!auth.isAdmin()) { <small class="muted">Le rôle ADMIN est requis pour les modifications.</small> }</form></section>
<section class="card table-card"><div class="section-title"><div><h2>Produits</h2><p class="muted">{{ categories().length }} catégorie(s)</p></div><button class="button ghost" (click)="load()">Actualiser</button></div>@if (error()) { <p class="error">{{ error() }}</p> }<div class="table-wrap"><table><thead><tr><th>Produit</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>État</th></tr></thead><tbody>@for (p of products(); track p.id) { <tr><td><strong>{{ p.name }}</strong><small class="id">{{ p.id }}</small></td><td>{{ categoryName(p.categoryId) }}</td><td>{{ p.price | currency:'EUR':'symbol':'1.2-2':'fr-FR' }}</td><td>{{ p.stock }}</td><td><span class="badge" [class.good]="p.status === 'DISPONIBLE'">{{ p.status }}</span></td></tr> } @empty { <tr><td colspan="5" class="empty">Aucun produit pour le moment.</td></tr> }</tbody></table></div></section></div>
` })
export class InventoryComponent implements OnInit {
  private readonly api = inject(ApiService); private readonly fb = inject(FormBuilder); readonly auth = inject(AuthService);
  readonly categories = signal<Category[]>([]); readonly products = signal<Product[]>([]); readonly error = signal('');
  readonly categoryForm = this.fb.nonNullable.group({ name: ['', Validators.required], description: [''] });
  readonly productForm = this.fb.nonNullable.group({ name: ['', Validators.required], price: [0.01, [Validators.required, Validators.min(0.01)]], stock: [0, [Validators.required, Validators.min(0)]], categoryId: ['', Validators.required] });
  ngOnInit(): void { this.load(); }
  load(): void { this.api.categories().subscribe({ next: p => this.categories.set(p.content), error: e => this.showError(e) }); this.api.products().subscribe({ next: p => this.products.set(p.content), error: e => this.showError(e) }); }
  categoryName(id: string): string { return this.categories().find(c => c.id === id)?.name ?? id; }
  createCategory(): void { if (this.categoryForm.invalid || !this.auth.isAdmin()) return; this.api.createCategory(this.categoryForm.getRawValue()).subscribe({ next: () => { this.categoryForm.reset(); this.load(); }, error: e => this.showError(e) }); }
  createProduct(): void { if (this.productForm.invalid || !this.auth.isAdmin()) return; const v = this.productForm.getRawValue(); this.api.createProduct({ ...v, price: Number(v.price), stock: Number(v.stock) }).subscribe({ next: () => { this.productForm.reset({ name: '', price: 0.01, stock: 0, categoryId: '' }); this.load(); }, error: e => this.showError(e) }); }
  private showError(e: HttpErrorResponse): void { this.error.set(e.error?.message ?? 'La requête a échoué. Vérifiez la Gateway et vos droits.'); }
}
