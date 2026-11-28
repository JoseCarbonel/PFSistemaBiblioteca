import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Libro {
  id: number;
  titulo: string;
  autor: string;
  isbn: string;
  stock: number;
}

export interface Usuario {
  id: number;
  nombre: string;
  email: string;
}

export interface Prestamo {
  id: number;
  usuario: Usuario;
  libro: Libro;
  fechaPrestamo: string;
  fechaVencimiento: string;
  fechaDevolucion: string | null;
  multa: number;
  estado: string;
}

export interface Reserva {
  id: number;
  usuario: Usuario;
  libro: Libro;
  fechaReserva: string;
  estado: string;
}

@Injectable({ providedIn: 'root' })
export class Biblioteca {
  private http = inject(HttpClient);

  // En Codespaces la API tiene la misma direccion pero con -8080 en lugar de -4200
  private url = location.hostname.includes('app.github.dev')
    ? location.origin.replace('-4200.', '-8080.') + '/api'
    : 'http://localhost:8080/api';

  // ----- Consultas de apoyo -----
  getLibros(titulo: string): Observable<Libro[]> {
    return this.http.get<Libro[]>(`${this.url}/libros`, { params: { titulo } });
  }

  getUsuarios(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.url}/usuarios`);
  }

  // ----- Proceso 1: préstamo -----
  solicitarPrestamo(usuarioId: number, libroId: number, dias: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${this.url}/prestamos`, { usuarioId, libroId, dias });
  }

  getPrestamos(usuarioId: number): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.url}/prestamos/usuario/${usuarioId}`);
  }

  // ----- Proceso 2: devolución -----
  devolverPrestamo(id: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${this.url}/prestamos/${id}/devolver`, {});
  }

  // ----- Proceso 3: reservas -----
  crearReserva(usuarioId: number, libroId: number): Observable<Reserva> {
    return this.http.post<Reserva>(`${this.url}/reservas`, { usuarioId, libroId });
  }

  getReservas(usuarioId: number): Observable<Reserva[]> {
    return this.http.get<Reserva[]>(`${this.url}/reservas/usuario/${usuarioId}`);
  }

  cancelarReserva(id: number): Observable<Reserva> {
    return this.http.put<Reserva>(`${this.url}/reservas/${id}/cancelar`, {});
  }
}