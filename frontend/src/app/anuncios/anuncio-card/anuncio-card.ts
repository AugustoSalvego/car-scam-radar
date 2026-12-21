import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { Anuncio, NOMES_MODELO } from '../anuncio.model';
import { MedidorRisco } from '../medidor-risco/medidor-risco';

/**
 * Cartão de um anúncio. Recebe o anúncio do componente pai (input)
 * e avisa o pai quando o usuário clica em excluir (output).
 */
@Component({
  selector: 'app-anuncio-card',
  imports: [CurrencyPipe, DecimalPipe, MedidorRisco],
  templateUrl: './anuncio-card.html',
  styleUrl: './anuncio-card.scss',
})
export class AnuncioCard {
  readonly anuncio = input.required<Anuncio>();
  readonly excluir = output<number>();

  protected readonly nomeModelo = computed(() => NOMES_MODELO[this.anuncio().modelo]);

  /** Diferença em % entre o preço do anúncio e a referência do modelo. */
  protected readonly diferencaReferencia = computed(() => {
    const { preco, precoReferencia } = this.anuncio();
    if (!precoReferencia) {
      return null;
    }
    return Math.round(((preco - precoReferencia) / precoReferencia) * 100);
  });

  protected confirmarExclusao(): void {
    const a = this.anuncio();
    if (confirm(`Tirar o ${this.nomeModelo()} ${a.ano} de ${a.cidade} do radar?`)) {
      this.excluir.emit(a.id);
    }
  }
}
