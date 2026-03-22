import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { HonorarioService, ImportacaoResponse } from '../services/honorario.service';

@Component({
  selector: 'app-upload-tabela',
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
    MatIconModule
  ],
  templateUrl: './upload-tabela.component.html'
})
export class UploadTabelaComponent {

  seccional = 'PE';
  anoVigencia = new Date().getFullYear();
  tenantId = '00000000-0000-0000-0000-000000000001';
  arquivoSelecionado: File | null = null;
  carregando = false;
  erro = '';

  seccionais = [
    'AC','AL','AM','AP','BA','CE','DF','ES','GO','MA','MG','MS','MT',
    'PA','PB','PE','PI','PR','RJ','RN','RO','RR','RS','SC','SE','SP','TO'
  ];

  constructor(
    private honorarioService: HonorarioService,
    private router: Router
    ) {
    console.log('UploadTabelaComponent carregado');
    }

  onArquivoSelecionado(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      this.arquivoSelecionado = input.files[0];
      this.erro = '';
    }
  }

  importar(): void {
    if (!this.arquivoSelecionado) {
      this.erro = 'Selecione um arquivo PDF.';
      return;
    }

    this.carregando = true;
    this.erro = '';

    this.honorarioService.importarTabela(
      this.tenantId,
      this.seccional,
      this.anoVigencia,
      this.arquivoSelecionado
    ).subscribe({
      next: (response: ImportacaoResponse) => {
        this.carregando = false;
        this.router.navigate(['/honorario/revisao'], {
          state: {
            importacao: response,
            tenantId: this.tenantId,
            seccional: this.seccional,
            anoVigencia: this.anoVigencia
          }
        });
      },
      error: (err) => {
        this.carregando = false;
        this.erro = 'Erro ao processar o PDF. Verifique o arquivo e tente novamente.';
        console.error(err);
      }
    });
  }

  irParaCalculadora(): void {
    console.log('Navegando para calculadora...');
    this.router.navigate(['/honorario/calcular']);
    }
}