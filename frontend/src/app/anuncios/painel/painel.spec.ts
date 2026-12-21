import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Anuncio } from '../anuncio.model';
import { Painel } from './painel';

function anuncio(id: number, modelo: Anuncio['modelo'], preco: number, nivel: Anuncio['nivel'], score: number): Anuncio {
  return {
    id, modelo, preco, nivel, score,
    link: `https://www.facebook.com/marketplace/item/${id}`,
    ano: 1985, cidade: 'Londrina', quilometragem: 100000,
    pedeSinal: false, recusaVisita: false, contaNova: false, fotosSuspeitas: false,
    criadoEm: '2026-12-20T21:00:00', motivos: [], precoReferencia: 25000,
  };
}

describe('Painel', () => {
  it('filtros recalculam a lista e o resumo na hora', async () => {
    TestBed.configureTestingModule({
      imports: [Painel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(Painel);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    http.expectOne('/api/anuncios').flush([
      anuncio(1, 'OPALA', 27000, 'BAIXO', 0),
      anuncio(2, 'OPALA', 12000, 'ALTO', 80),
      anuncio(3, 'CHEVETTE', 16000, 'MEDIO', 35),
    ]);
    await fixture.whenStable();

    const painel = fixture.componentInstance as unknown as {
      visiveis: () => Anuncio[];
      resumo: () => { total: number; pular: number };
      filtroModelo: { set(v: string): void };
      esconderAltoRisco: { set(v: boolean): void };
    };
    expect(painel.visiveis().length).toBe(3);
    expect(painel.resumo().pular).toBe(1);

    painel.esconderAltoRisco.set(true);
    expect(painel.visiveis().map((a) => a.id)).toEqual([1, 3]);

    painel.filtroModelo.set('CHEVETTE');
    expect(painel.visiveis().map((a) => a.id)).toEqual([3]);
    expect(painel.resumo().total).toBe(1);

    await fixture.whenStable();
    expect(fixture.nativeElement.querySelectorAll('app-anuncio-card').length).toBe(1);
    http.verify();
  });
});
