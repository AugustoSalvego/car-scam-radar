import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, debounceTime, map, of, switchMap } from 'rxjs';
import { DadosAnuncio, Modelo } from '../anuncio.model';
import { AnuncioService } from '../anuncio.service';
import { MedidorRisco } from '../medidor-risco/medidor-risco';

type Campo = keyof DadosAnuncio;

const MENSAGENS: Record<string, string> = {
  required: 'Campo obrigatório',
  pattern: 'O link precisa começar com http:// ou https://',
  min: 'Valor muito baixo',
  max: 'Valor muito alto',
  maxlength: 'Texto muito longo',
};

/**
 * Formulário reativo de cadastro.
 * Enquanto você digita, a prévia do risco é recalculada no back-end:
 * valueChanges -> debounceTime (espera parar de digitar) -> switchMap (cancela a chamada anterior).
 */
@Component({
  selector: 'app-anuncio-form',
  imports: [ReactiveFormsModule, MedidorRisco],
  templateUrl: './anuncio-form.html',
  styleUrl: './anuncio-form.scss',
})
export class AnuncioForm {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly service = inject(AnuncioService);

  protected readonly modelos: { valor: Modelo; nome: string }[] = [
    { valor: 'OPALA', nome: 'Opala' },
    { valor: 'CHEVETTE', nome: 'Chevette' },
  ];

  protected readonly alertas: { campo: Campo; texto: string }[] = [
    { campo: 'pedeSinal', texto: 'Pede sinal ou Pix antes de eu ver o carro' },
    { campo: 'recusaVisita', texto: 'Não deixa ver pessoalmente / levar na vistoria' },
    { campo: 'contaNova', texto: 'Perfil do vendedor é novo' },
    { campo: 'fotosSuspeitas', texto: 'Fotos sem placa, da internet ou repetidas' },
  ];

  protected readonly form = this.fb.group({
    link: ['', [Validators.required, Validators.pattern(/^https?:\/\/.+/)]],
    modelo: this.fb.control<Modelo>('OPALA'),
    ano: this.fb.control<number | null>(null, [Validators.required, Validators.min(1950), Validators.max(2030)]),
    preco: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    cidade: ['', [Validators.required, Validators.maxLength(80)]],
    quilometragem: this.fb.control<number | null>(null, [Validators.min(0)]),
    pedeSinal: false,
    recusaVisita: false,
    contaNova: false,
    fotosSuspeitas: false,
  });

  protected readonly salvando = signal(false);
  protected readonly mensagem = signal<{ tipo: 'ok' | 'erro'; texto: string } | null>(null);

  /** Prévia do risco: um signal alimentado pelo Observable de mudanças do formulário. */
  protected readonly previa = toSignal(
    this.form.valueChanges.pipe(
      debounceTime(400),
      map(() => this.form.getRawValue()),
      switchMap((dados) =>
        dados.preco === null
          ? of(null)
          : this.service.simular(dados).pipe(catchError(() => of(null))),
      ),
    ),
    { initialValue: null },
  );

  protected erroDo(campo: Campo): string | null {
    const controle = this.form.controls[campo];
    if (!controle.errors || !(controle.touched || controle.dirty)) {
      return null;
    }
    if (controle.errors['servidor']) {
      return controle.errors['servidor'];
    }
    const tipo = Object.keys(controle.errors)[0];
    return MENSAGENS[tipo] ?? 'Valor inválido';
  }

  protected enviar(): void {
    this.mensagem.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.mensagem.set(null);

    this.service.salvar(this.form.getRawValue()).subscribe({
      next: (anuncio) => {
        this.salvando.set(false);
        this.mensagem.set({ tipo: 'ok', texto: `Salvo! Risco ${anuncio.score}/100.` });
        this.form.reset();
      },
      error: (erro: HttpErrorResponse) => {
        this.salvando.set(false);
        this.mostrarErroDoServidor(erro);
      },
    });
  }

  /** Coloca a mensagem que o Spring devolveu embaixo do campo certo. */
  private mostrarErroDoServidor(erro: HttpErrorResponse): void {
    const erros: Record<string, string> | undefined = erro.error?.erros;
    if (erro.status === 400 && erros) {
      for (const [campo, texto] of Object.entries(erros)) {
        const controle = this.form.get(campo);
        controle?.setErrors({ servidor: texto });
        controle?.markAsTouched();
      }
      this.mensagem.set({ tipo: 'erro', texto: 'Confira os campos destacados.' });
      return;
    }
    this.mensagem.set({ tipo: 'erro', texto: 'Não consegui salvar. O back-end está rodando?' });
  }
}
