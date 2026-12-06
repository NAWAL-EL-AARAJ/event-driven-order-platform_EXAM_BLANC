export interface Page<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; last: boolean; }
export interface Customer { id: string; name: string; address: string; email: string; phone: string; }
export interface Category { id: string; name: string; description: string; }
export type ProductStatus = 'DISPONIBLE' | 'RUPTURE' | 'PRODUCTION' | 'ABANDON';
export interface Product { id: string; name: string; price: number; stock: number; status: ProductStatus; categoryId: string; }
export interface OrderLine { id: string; productId: string; quantity: number; unitPrice: number; discount: number; }
export type OrderStatus = 'CREE' | 'ACTIVEE' | 'ABANDONNEE' | 'EN_PREPARATION' | 'EXPEDIEE' | 'LIVREE';
export interface Order { id: string; customerId: string; orderDate: string; deliveryDate: string; deliveryAddress: string; status: OrderStatus; totalAmount: number; lines: OrderLine[]; }
export interface OrderWindowStats { windowStart: string; windowEnd: string; orderCount: number; totalAmount: number; }
export interface CreateOrderRequest { customerId: string; deliveryDate: string; deliveryAddress: string; lines: Array<Pick<OrderLine, 'productId' | 'quantity' | 'unitPrice' | 'discount'>>; }
