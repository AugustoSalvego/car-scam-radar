import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Anuncio, Modelo } from '../anuncio.model';
import { AnuncioService } from '../anuncio.service';
import { AnuncioCard } from '../anuncio-card/anuncio-card';
import { AnuncioForm } from '../anuncio-form/anuncio-form';

type FiltroModelo = 'TODOS' | Modelo;
type Ordem = 'risco' | 'preco' | 'ano';

const PRECO_TETO = 30000;

/**
 * Página principal. Os filtros são signals; a lista visível e o resumo são computed().
 * Mudou um filtro -> o Angular recalcula só o que depende dele e atualiza a tela.
 */
@Component({
  selector: 'app-painel',
  imports: [FormsModule, CurrencyPipe, AnuncioCard, AnuncioForm],
  templateUrl: './painel.html',
  styleUrl: './painel.scss',
})
export class Painel implements OnInit {
  protected readonly service = inject(AnuncioService);

  protected readonly precoTeto = PRECO_TETO;
  protected readonly filtroModelo = signal<FiltroModelo>('TODOS');
  protected readonly precoMaximo = signal(PRECO_TETO);
  protected readonly esconderAltoRisco = signal(false);
  protected readonly ordem = signal<Ordem>('risco');

  protected readonly visiveis = computed(() => {
    const modelo = this.filtroModelo();
    const maximo = this.precoMaximo();
    const esconder = this.esconderAltoRisco();

    const filtrados = this.service
      .anuncios()
      .filter((a) => modelo === 'TODOS' || a.modelo === modelo)
      .filter((a) => a.preco <= maximo)
      .filter((a) => !esconder || a.nivel !== 'ALTO');

    return ordenar(filtrados, this.ordem());
  });

  protected readonly resumo = computed(() => {
    const lista = this.visiveis();
    return {
      total: lista.length,
      seguros: lista.filter((a) => a.nivel === 'BAIXO').length,
      cuidado: lista.filter((a) => a.nivel === 'MEDIO').length,
      pular: lista.filter((a) => a.nivel === 'ALTO').length,
      mediana: mediana(lista.map((a) => a.preco)),
    };
  });

  ngOnInit(): void {
    this.service.carregar();
  }

  /** Binding de evento: lê o valor do slider e atualiza o signal. */
  protected aoMudarPreco(evento: Event): void {
    this.precoMaximo.set(Number((evento.target as HTMLInputElement).value));
  }

  protected excluir(id: number): void {
    this.service.excluir(id).subscribe();
  }
}

function ordenar(lista: Anuncio[], ordem: Ordem): Anuncio[] {
  const copia = [...lista];
  switch (ordem) {
    case 'preco':
      return copia.sort((a, b) => a.preco - b.preco);
    case 'ano':
      return copia.sort((a, b) => b.ano - a.ano);
    default:
      return copia.sort((a, b) => a.score - b.score || a.preco - b.preco);
  }
}

function mediana(valores: number[]): number | null {
  if (valores.length === 0) {
    return null;
  }
  const ordenados = [...valores].sort((a, b) => a - b);
  const meio = Math.floor(ordenados.length / 2);
  return ordenados.length % 2 ? ordenados[meio] : (ordenados[meio - 1] + ordenados[meio]) / 2;
}
