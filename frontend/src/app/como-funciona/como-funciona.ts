import { Component } from '@angular/core';

interface Regra {
  sinal: string;
  pontos: number;
  porque: string;
}

/** Página estática que explica a nota de risco (segunda rota do app). */
@Component({
  selector: 'app-como-funciona',
  templateUrl: './como-funciona.html',
  styleUrl: './como-funciona.scss',
})
export class ComoFunciona {
  protected readonly regras: Regra[] = [
    { sinal: 'Preço até 50% da referência', pontos: 35, porque: 'Opala inteiro pela metade do preço quase sempre é isca.' },
    { sinal: 'Preço entre 50% e 70% da referência', pontos: 20, porque: 'Pode ser pechincha, mas merece desconfiança.' },
    { sinal: 'Pede sinal ou Pix antes de ver o carro', pontos: 30, porque: 'É o golpe mais comum em marketplace.' },
    { sinal: 'Ano fora da fabricação do modelo', pontos: 30, porque: 'Opala saiu de 1968 a 1992 e Chevette de 1973 a 1993.' },
    { sinal: 'Não deixa ver pessoalmente ou vistoriar', pontos: 25, porque: 'Vendedor honesto não esconde o carro.' },
    { sinal: 'Perfil do vendedor é novo', pontos: 15, porque: 'Contas criadas para golpe costumam ter poucos dias.' },
    { sinal: 'Fotos sem placa, da internet ou repetidas', pontos: 15, porque: 'Faça a busca reversa da imagem no Google.' },
    { sinal: 'Link fora dos sites conhecidos', pontos: 10, porque: 'Sites desconhecidos não têm denúncia nem histórico.' },
    { sinal: 'Quilometragem baixa demais para a idade', pontos: 10, porque: 'Menos de 1.500 km por ano em carro de 20+ anos: confira os documentos.' },
  ];
}
