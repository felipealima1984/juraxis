import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { HonorarioService, TabelaItem, ImportacaoResponse } from '../services/honorario.service';

@Component({
  selector: 'app-revisao-tabela',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatTableModule,
    MatInputModule,
    MatFormFieldModule,
    MatIconModule
  ],
  templateUrl: './revisao-tabela.component.html'
})
export class RevisaoTabelaComponent {

  importacao: ImportacaoResponse | null = null;
  tenantId = '';
  seccional = '';
  anoVigencia = 0;
  itens: TabelaItem[] = [];
  carregando = false;
  erro = '';

  colunas = ['tipoAcao', 'percentualMinimo', 'percentualMaximo', 'valorMinimoFixo', 'instancia', 'acoes'];

  constructor(
    private honorarioService: HonorarioService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {
    const nav = this.router.getCurrentNavigation();
    const state = nav?.extras?.state as any;
    if (state) {
      this.importacao = state.importacao;
      this.tenantId = state.tenantId;
      this.seccional = state.seccional;
      this.anoVigencia = state.anoVigencia;
      this.itens = [...(state.importacao?.itensPreview || [])];
    }
  }

  adicionarItem(): void {
    const novoItem: TabelaItem = {
      tipoAcao: '',
      descricao: '',
      percentualMinimo: 0,
      percentualMaximo: 0,
      valorMinimoFixo: 0,
      valorMaximoFixo: 0,
      instancia: 'TODAS',
      ordem: this.itens.length
    };
    this.itens = [...this.itens, novoItem];
    this.cdr.detectChanges();
  }

  removerItem(index: number): void {
    this.itens.splice(index, 1);
    this.itens = [...this.itens];
    this.cdr.detectChanges();
  }

  confirmar(): void {
    console.log('confirmar() chamado');
    console.log('importacao:', this.importacao);
    console.log('itens:', this.itens.length);

    if (!this.importacao || this.itens.length === 0) {
      console.log('Sem importacao ou itens');
      this.erro = 'Nenhum item para confirmar.';
      this.cdr.detectChanges();
      return;
    }

    const itensValidos = this.itens.filter(i => i.tipoAcao.trim() !== '');
    console.log('itensValidos:', itensValidos.length);

    if (itensValidos.length === 0) {
      this.erro = 'Preencha ao menos um tipo de acao antes de confirmar.';
      this.cdr.detectChanges();
      return;
    }

    this.carregando = true;
    this.cdr.detectChanges();
    console.log('Chamando API...');

    this.honorarioService.confirmarImportacao(
      this.importacao.importacaoId,
      this.tenantId,
      this.seccional,
      this.anoVigencia,
      itensValidos
    ).subscribe({
      next: () => {
        console.log('API retornou sucesso');
        this.carregando = false;
        this.cdr.detectChanges();
        this.router.navigate(['/honorario/calcular'], {
          state: { mensagemSucesso: 'Tabela importada com sucesso!' }
        });
      },
      error: (err) => {
        console.log('API retornou erro', err);
        this.carregando = false;
        this.erro = 'Erro ao confirmar tabela.';
        this.cdr.detectChanges();
      }
    });
  }

  formatarMoeda(valor: number | null): string {
    if (valor == null || valor === 0) return '';
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }

  parseMoeda(valor: string): number {
    if (!valor) return 0;
    return parseFloat(
      valor.replace(/[R$\s.]/g, '').replace(',', '.')
    ) || 0;
  }
}