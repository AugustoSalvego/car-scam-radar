// Tipos que espelham os DTOs do back-end (AnuncioRequest / AnuncioResponse / ResultadoAnalise).

export type Modelo = 'OPALA' | 'CHEVETTE';
export type NivelRisco = 'BAIXO' | 'MEDIO' | 'ALTO';

/** O que o formulário envia para a API. */
export interface DadosAnuncio {
  link: string;
  modelo: Modelo;
  ano: number | null;
  preco: number | null;
  cidade: string;
  quilometragem: number | null;
  pedeSinal: boolean;
  recusaVisita: boolean;
  contaNova: boolean;
  fotosSuspeitas: boolean;
}

/** Resultado da análise de risco calculada no back-end. */
export interface Analise {
  score: number;
  nivel: NivelRisco;
  motivos: string[];
  precoReferencia: number | null;
}

/** Anúncio salvo, já com a análise. */
export interface Anuncio extends Analise {
  id: number;
  link: string;
  modelo: Modelo;
  ano: number;
  preco: number;
  cidade: string;
  quilometragem: number | null;
  pedeSinal: boolean;
  recusaVisita: boolean;
  contaNova: boolean;
  fotosSuspeitas: boolean;
  criadoEm: string;
}

export const NOMES_MODELO: Record<Modelo, string> = {
  OPALA: 'Opala',
  CHEVETTE: 'Chevette',
};

export const ROTULOS_NIVEL: Record<NivelRisco, string> = {
  BAIXO: 'Pode ir atrás',
  MEDIO: 'Vá com cuidado',
  ALTO: 'Pula pro próximo',
};
