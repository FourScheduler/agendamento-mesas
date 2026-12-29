import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { LoginPage } from './login-page';
import { authInterceptor } from '../../core/auth/auth.interceptor';

describe('Login separado do mapa', () => {
  let http: HttpTestingController;
  beforeEach(() => {
    localStorage.clear();
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  });
  afterEach(() => { localStorage.clear(); sessionStorage.clear(); http.verify(); });

  it.each([['ADMIN', '/admin/mesas'], ['USUARIO', '/mapa']])('abre o destino de %s sem cadastro', async (perfil, destino) => {
    TestBed.inject(ActivatedRoute).snapshot.queryParams = { microsoft: 'sucesso' };
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    http.expectOne('/api/auth/sso/sessao').flush({ token: 'token', tipo: 'Bearer', usuario: { id: null, perfil } });
    await fixture.whenStable();
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith([destino], { queryParams: {}, replaceUrl: true });
  });

  it('inicia o login pela API própria e recupera data e mesa após o retorno da Microsoft', async () => {
    const route = TestBed.inject(ActivatedRoute);
    vi.spyOn(route.snapshot, 'queryParamMap', 'get').mockImplementation(() => convertToParamMap(route.snapshot.queryParams));
    route.snapshot.queryParams = { retorno: 'agendamento', data: '2026-10-29', mesaId: '44' };
    const inicio = TestBed.createComponent(LoginPage);
    inicio.detectChanges();
    const link = inicio.nativeElement.querySelector('.entrar-microsoft') as HTMLAnchorElement;
    expect(link.getAttribute('href')).toBe('/oauth2/authorization/entra');

    link.addEventListener('click', evento => evento.preventDefault(), { once: true });
    link.click();
    inicio.destroy();

    route.snapshot.queryParams = { microsoft: 'sucesso' };
    const retorno = TestBed.createComponent(LoginPage);
    retorno.detectChanges();
    expect(retorno.nativeElement.querySelector('[role=status]').textContent).toContain('Conectando');

    const troca = http.expectOne({ url: '/api/auth/sso/sessao', method: 'POST' });
    expect(troca.request.headers.has('Authorization')).toBe(false);
    expect(troca.request.withCredentials).toBe(true);

    const usuario = { id: 7, nome: 'Maria', email: 'maria@teste.com', perfil: 'ADMIN' };
    troca.flush({ token: 'token-microsoft', tipo: 'Bearer', usuario });
    await retorno.whenStable();

    expect(TestBed.inject(AuthService).usuario()).toEqual(usuario);
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith(['/agendamento'], {
      queryParams: { data: '2026-10-29', mesaId: '44' }, replaceUrl: true,
    });
  });

  it.each(['cancelado', 'indisponivel', 'falha'])('exibe retorno Microsoft %s sem trocar a sessão', status => {
    TestBed.inject(ActivatedRoute).snapshot.queryParams = { microsoft: status };
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role=alert]')?.textContent).toBeTruthy();
    http.expectNone('/api/auth/sso/sessao');
  });

  it('exibe o cartão de login com título, divisor e nota corporativa', () => {

    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('h1')?.textContent).toContain('Agendamento de Mesas');
    expect(el.querySelector('.login__microsoft')?.textContent).toContain('Entrar com a Microsoft');
    expect(el.querySelector('input[type=password]')).toBeNull();
    expect(el.querySelector('.login__nota')?.textContent).toContain('contas corporativas');
  });

  it('explica o bloqueio e permite tentar de novo', async () => {

    TestBed.inject(ActivatedRoute).snapshot.queryParams = { microsoft: 'sucesso' };
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    http.expectOne('/api/auth/sso/sessao').flush(null, { status: 403, statusText: 'Forbidden' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role=alert]').textContent).toContain('Acesso bloqueado');
    expect(fixture.nativeElement.querySelector('.entrar-microsoft').hasAttribute('aria-disabled')).toBe(false);
    expect(TestBed.inject(Router).navigate).not.toHaveBeenCalled();
  });
});
