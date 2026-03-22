import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { HonorarioService, HonorarioRequest, HonorarioResponse, TabelaItem } from '../services/honorario.service';

@Component({
  selector: 'app-calcular',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    MatDividerModule
  ],
  templateUrl: './calcular.component.html'
})
export class CalcularComponent implements OnInit {

  tenantId = '00000000-0000-0000-0000-000000000001';
  itens: TabelaItem[] = [];
  instancias: string[] = [];
  itemSelecionado: TabelaItem | null = null;
  instanciaSelecionada = '';
  valorCausa: number | null = null;
  carregando = false;
  carregandoItens = false;
  erro = '';
  erroItens = '';
  resultado: HonorarioResponse | null = null;
  mensagemSucesso = '';

  constructor(
    private honorarioService: HonorarioService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {
    const nav = this.router.getCurrentNavigation();
    const state = nav?.extras?.state as any;
    if (state?.mensagemSucesso) {
      this.mensagemSucesso = state.mensagemSucesso;
      setTimeout(() => {
        this.mensagemSucesso = '';
        this.cdr.detectChanges();
      }, 4000);
    }
  }

  ngOnInit(): void {
    this.carregarItens();
  }

  carregarItens(): void {
    this.carregandoItens = true;
    this.honorarioService.listarItens(this.tenantId).subscribe({
      next: (itens) => {
        this.itens = [...itens];
        this.instancias = [...new Set(
          itens.map(i => i.instancia).filter(i => i && i !== 'TODAS')
        )];
        this.carregandoItens = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.erroItens = 'Nenhuma tabela encontrada. Importe o PDF da sua seccional primeiro.';
        this.carregandoItens = false;
        this.cdr.detectChanges();
      }
    });
  }

  calcular(): void {
    if (!this.itemSelecionado || !this.valorCausa || this.valorCausa <= 0) {
      this.erro = 'Selecione o tipo de ação e informe o valor da causa.';
      return;
    }

    this.carregando = true;
    this.erro = '';
    this.resultado = null;
    this.cdr.detectChanges();

    const request: HonorarioRequest = {
      tenantId: this.tenantId,
      tipoAcao: this.itemSelecionado.tipoAcao,
      valorCausa: this.valorCausa!,
      instancia: this.instanciaSelecionada || undefined
    };

    this.honorarioService.calcular(request).subscribe({
      next: (res: HonorarioResponse) => {
        this.carregando = false;
        this.resultado = res;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.carregando = false;
        this.erro = err.error?.message || 'Erro ao calcular.';
        this.cdr.detectChanges();
      }
    });
  }

  limpar(): void {
    this.itemSelecionado = null;
    this.instanciaSelecionada = '';
    this.valorCausa = null;
    this.resultado = null;
    this.erro = '';
    this.cdr.detectChanges();
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }

  parseValor(valor: string): number | null {
    if (!valor) return null;
    const limpo = valor
      .replace(/[R$\s]/g, '')
      .replace(/\./g, '')
      .replace(',', '.');
    const numero = parseFloat(limpo);
    return isNaN(numero) ? null : numero;
  }
}