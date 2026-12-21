import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Analise, Anuncio, DadosAnuncio } from './anuncio.model';

/**
 * Fala com a API do Spring Boot e guarda a lista de anúncios num signal.
 * Qualquer componente que lê `anuncios()` é atualizado sozinho quando a lista muda.
 */
@Injectable({ providedIn: 'root' })
export class AnuncioService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/anuncios';

  private readonly lista = signal<Anuncio[]>([]);
  readonly anuncios = this.lista.asReadonly();
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);

  carregar(): void {
    this.carregando.set(true);
    this.http.get<Anuncio[]>(this.url).subscribe({
      next: (anuncios) => {
        this.lista.set(anuncios);
        this.erro.set(null);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não consegui falar com a API. O back-end (Spring Boot) está rodando na porta 8080?');
        this.carregando.set(false);
      },
    });
  }

  /** Depois de salvar, recarrega tudo: a nota dos outros anúncios pode mudar (a referência de preço é a mediana). */
  salvar(dados: DadosAnuncio): Observable<Anuncio> {
    return this.http.post<Anuncio>(this.url, dados).pipe(tap(() => this.carregar()));
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`).pipe(tap(() => this.carregar()));
  }

  /** Calcula o risco sem salvar. Usado na prévia enquanto você preenche o formulário. */
  simular(dados: DadosAnuncio): Observable<Analise> {
    return this.http.post<Analise>(`${this.url}/simular`, dados);
  }
}
