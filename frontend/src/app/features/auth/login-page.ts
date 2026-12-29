import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, signal, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';


const RETORNO_MICROSOFT = 'agendamento_mesas_retorno_microsoft';

@Component({
  selector: 'app-login-page',
  standalone: true,
  templateUrl: './login-page.html',
  styleUrl: './login-page.css',
})
export class LoginPage implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private retornoMicrosoft: URLSearchParams | null = null;

  readonly urlMicrosoft = '/oauth2/authorization/entra';


  readonly conectandoMicrosoft = signal(false);
  readonly erro = signal(this.route.snapshot.queryParamMap.get('sessao') === 'expirada'
    ? 'Sua sessão expirou. Entre novamente.' : '');

  ngOnInit(): void {
    const status = this.route.snapshot.queryParamMap.get('microsoft');
    if (!status) return;

    this.retornoMicrosoft = new URLSearchParams(sessionStorage.getItem(RETORNO_MICROSOFT) ?? '');
    sessionStorage.removeItem(RETORNO_MICROSOFT);
    switch (status) {
      case 'sucesso':
        void this.concluirMicrosoft();
        break;
      case 'cancelado':
        this.erro.set('O login com a Microsoft foi cancelado. Você pode tentar novamente.');
        break;
      case 'indisponivel':
        this.erro.set('O acesso com a Microsoft está indisponível neste ambiente.');
        break;
      default:
        this.erro.set('Não foi possível entrar com a Microsoft. Tente novamente.');
    }
  }

  prepararMicrosoft(evento: MouseEvent): void {

    if (this.conectandoMicrosoft()) {
      evento.preventDefault();
      return;
    }

    const { rota, queryParams } = this.destino();
    sessionStorage.setItem(RETORNO_MICROSOFT, new URLSearchParams({ retorno: this.route.snapshot.queryParamMap.has('retorno') ? rota.slice(1) : '', ...queryParams }).toString());
  }

  private async concluirMicrosoft(): Promise<void> {
    this.conectandoMicrosoft.set(true);
    try {
      await firstValueFrom(this.auth.concluirLoginMicrosoft());
      const { rota, queryParams } = this.destino();
      await this.router.navigate([rota], { queryParams, replaceUrl: true });
    } catch (erro) {
      this.erro.set(erro instanceof HttpErrorResponse && erro.status === 403
        ? 'Acesso bloqueado. Fale com a administração.'
        : 'Não foi possível concluir o login com a Microsoft. Tente novamente.');
    } finally {
      this.conectandoMicrosoft.set(false);
    }
  }

  private destino() {
    const params = this.retornoMicrosoft ?? this.route.snapshot.queryParamMap;
    const rota = params.get('retorno') === 'agendamento' ? '/agendamento' : '/mapa';
    const data = params.get('data');
    const mesaId = params.get('mesaId');
    const queryParams: Record<string, string> = {};
    if (data && /^\d{4}-\d{2}-\d{2}$/.test(data)) queryParams['data'] = data;
    if (mesaId && /^\d+$/.test(mesaId)) queryParams['mesaId'] = mesaId;
    if (params.get('retorno') !== 'agendamento' && !data && !mesaId && this.auth.usuario()?.perfil === 'ADMIN') {
      return { rota: '/admin/mesas', queryParams };
    }
    return { rota, queryParams };
  }
}
