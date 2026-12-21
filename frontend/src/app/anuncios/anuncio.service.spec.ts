import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Anuncio } from './anuncio.model';
import { AnuncioService } from './anuncio.service';

const OPALA: Anuncio = {
  id: 1,
  link: 'https://www.facebook.com/marketplace/item/1',
  modelo: 'OPALA',
  ano: 1979,
  preco: 27500,
  cidade: 'Londrina',
  quilometragem: 98000,
  pedeSinal: false,
  recusaVisita: false,
  contaNova: false,
  fotosSuspeitas: false,
  criadoEm: '2026-12-20T21:00:00',
  score: 0,
  nivel: 'BAIXO',
  motivos: [],
  precoReferencia: 28000,
};

describe('AnuncioService', () => {
  let service: AnuncioService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AnuncioService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carrega a lista da API e guarda no signal', () => {
    service.carregar();
    expect(service.carregando()).toBe(true);

    http.expectOne('/api/anuncios').flush([OPALA]);

    expect(service.anuncios()).toEqual([OPALA]);
    expect(service.carregando()).toBe(false);
    expect(service.erro()).toBeNull();
  });

  it('mostra um erro amigável quando a API está fora do ar', () => {
    service.carregar();
    http.expectOne('/api/anuncios').flush(null, { status: 0, statusText: 'Unknown Error' });

    expect(service.erro()).toContain('8080');
  });

  it('recarrega a lista depois de salvar', () => {
    const { id, criadoEm, score, nivel, motivos, precoReferencia, ...dados } = OPALA;

    service.salvar(dados).subscribe();
    const post = http.expectOne({ method: 'POST', url: '/api/anuncios' });
    expect(post.request.body.modelo).toBe('OPALA');
    post.flush(OPALA);

    http.expectOne({ method: 'GET', url: '/api/anuncios' }).flush([OPALA]);
    expect(service.anuncios().length).toBe(1);
  });
});
