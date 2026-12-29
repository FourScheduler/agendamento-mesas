import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { firstValueFrom, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Sessao {
  token: string;
  tipo: string;
  usuario: { id: number | null; nome: string; email: string; perfil: string };
}

export interface UsuarioAdminResumo {
  id: number | string;
  nome: string;
  email: string;
  perfil: string;
  ativo: boolean;
}

const TOKEN_KEY = 'agendamento_mesas_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly tokenArmazenado = signal(localStorage.getItem(TOKEN_KEY) ?? '');
  private restauracao: Promise<boolean> | null = null;

  readonly sessao = signal<Sessao | null>(null);
  readonly autenticado = computed(() => !!this.sessao()?.token);
  readonly usuario = computed(() => this.sessao()?.usuario ?? null);
  readonly token = computed(() => this.sessao()?.token ?? this.tokenArmazenado());

  atualizarPerfil() {
    const token = this.sessao()?.token;
    if (!token) return;
    this.http.get<Sessao['usuario']>(environment.apiUrl + '/auth/perfil').subscribe({
      next: usuario => this.sessao.update(s => s?.token === token ? { ...s, usuario } : s),
      error: () => { /* A confirmação já ocorreu. A próxima restauração relê o perfil. */ },
    });
  }

  concluirLoginMicrosoft() {
    return this.http.post<Sessao>(`${environment.apiUrl}/auth/sso/sessao`, {}, { withCredentials: true }).pipe(
      tap(sessao => this.salvarSessao(sessao)),
    );
  }

  logout(expirada = false) {
    const currentUrl = this.router.parseUrl(this.router.url || '/');
    const path = currentUrl.root.children['primary']?.segments.map(segment => segment.path).join('/');
    const retorno = path === 'mapa' ? 'mapa' : 'agendamento';
    const data = currentUrl.queryParams['data'];
    const mesaId = currentUrl.queryParams['mesaId'];
    this.limparSessao();
    const queryParams: Record<string, string> = expirada ? { sessao: 'expirada', retorno } : {};
    if (expirada && typeof data === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(data)) queryParams['data'] = data;
    if (expirada && typeof mesaId === 'string' && /^\d+$/.test(mesaId)) queryParams['mesaId'] = mesaId;
    void this.router.navigate(['/login'], { queryParams });
  }

  restaurarSessaoSeValida(): Promise<boolean> {
    const token = this.token();
    if (!token) return Promise.resolve(false);
    if (this.sessao()?.token === token) return Promise.resolve(true);
    if (this.restauracao) return this.restauracao;

    this.restauracao = firstValueFrom(this.http.get<Sessao['usuario']>(`${environment.apiUrl}/auth/perfil`, {
      headers: { Authorization: `Bearer ${token}` },
    })).then(perfil => {
      // Uma resposta antiga não pode restaurar uma sessão encerrada durante a consulta.
      if (this.tokenArmazenado() !== token) return false;
      this.sessao.set({ token, tipo: 'Bearer', usuario: perfil });
      return true;
    }).catch(() => {
      if (this.tokenArmazenado() === token) this.limparSessao();
      return false;
    }).finally(() => { this.restauracao = null; });
    return this.restauracao;
  }

  private salvarSessao(sessao: Sessao) {
    localStorage.setItem(TOKEN_KEY, sessao.token);
    this.tokenArmazenado.set(sessao.token);
    this.sessao.set(sessao);
  }

  private limparSessao() {
    localStorage.removeItem(TOKEN_KEY);
    this.tokenArmazenado.set('');
    this.sessao.set(null);
  }
}
