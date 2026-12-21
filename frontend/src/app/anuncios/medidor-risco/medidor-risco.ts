import { Component, computed, input } from '@angular/core';
import { NivelRisco, ROTULOS_NIVEL } from '../anuncio.model';

/**
 * Barrinha que mostra a nota de risco (0 a 100) com a cor do nível.
 * Recebe os dados por input() e recalcula o rótulo com computed().
 */
@Component({
  selector: 'app-medidor-risco',
  template: `
    <div class="medidor" [class]="'nivel-' + nivel()">
      <div class="medidor__topo">
        <span class="medidor__nota">{{ score() }}<small>/100</small></span>
        <span class="medidor__rotulo">{{ rotulo() }}</span>
      </div>
      <div class="medidor__trilho" role="meter" [attr.aria-valuenow]="score()" aria-valuemin="0" aria-valuemax="100">
        <div class="medidor__barra" [style.width.%]="score()"></div>
      </div>
    </div>
  `,
  styles: `
    .medidor { display: grid; gap: 6px; }
    .medidor__topo { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; }
    .medidor__nota { font-family: var(--fonte-titulo); font-size: 1.6rem; line-height: 1; color: var(--cor-nivel); }
    .medidor__nota small { font-size: 0.8rem; color: var(--tinta-suave); margin-left: 2px; }
    .medidor__rotulo { font-weight: 700; font-size: 0.85rem; text-transform: uppercase; letter-spacing: 0.04em; color: var(--cor-nivel); }
    .medidor__trilho { height: 8px; border-radius: 999px; background: var(--trilho); overflow: hidden; }
    .medidor__barra { height: 100%; background: var(--cor-nivel); border-radius: inherit; transition: width 300ms ease; }
  `,
})
export class MedidorRisco {
  readonly score = input.required<number>();
  readonly nivel = input.required<NivelRisco>();
  protected readonly rotulo = computed(() => ROTULOS_NIVEL[this.nivel()]);
}
