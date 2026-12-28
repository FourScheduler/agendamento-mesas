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

  it.each(['USUARIO', 'ADMIN'])('autentica como %s e abre o mapa com a identidade e o token preservados', async perfil => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.componentInstance.email = 'maria@teste.com';
    fixture.componentInstance.senha = 'senha-teste';
    const entrando = fixture.componentInstance.entrar();
    const usuario = { id: 7, nome: 'Maria', email: 'maria@teste.com', perfil };
    const request = http.expectOne('/api/auth/login');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({ token: 'token', tipo: 'Bearer', usuario });
    await entrando;
    expect(TestBed.inject(AuthService).usuario()).toEqual(usuario);
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith(['/mapa'], { queryParams: {} });
    expect(fixture.componentInstance.senha).toBe('');
  });

  it('mantém o login em caso de 401 e apaga a senha digitada', async () => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.componentInstance.email = 'maria@teste.com';
    fixture.componentInstance.senha = 'incorreta';
    const entrando = fixture.componentInstance.entrar();
    http.expectOne('/api/auth/login').flush({}, { status: 401, statusText: 'Unauthorized' });
    await entrando;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role=alert]').textContent).toContain('E-mail ou senha inválidos');
    expect(fixture.componentInstance.senha).toBe('');
    expect(TestBed.inject(Router).navigate).not.toHaveBeenCalled();
  });

  it.each(['USUARIO', 'ADMIN'])('preserva retorno explícito para a lista com data e mesa como %s', async perfil => {
    TestBed.inject(ActivatedRoute).snapshot.queryParams = {
      retorno: 'agendamento', data: '2026-10-29', mesaId: '44',
    };
    const fixture = TestBed.createComponent(LoginPage);
    fixture.componentInstance.email = 'maria@teste.com';
    fixture.componentInstance.senha = 'senha-teste';
    const entrando = fixture.componentInstance.entrar();
    http.expectOne('/api/auth/login').flush({
      token: 'token', tipo: 'Bearer',
      usuario: { id: 7, nome: 'Maria', email: 'maria@teste.com', perfil },
    });
    await entrando;
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith(['/agendamento'], {
      queryParams: { data: '2026-10-29', mesaId: '44' },
    });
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
    expect(el.querySelector('.login__divisor')?.textContent).toContain('ou');
    expect(el.querySelector('.login__nota')?.textContent).toContain('contas corporativas');
  });

  it('revela o formulário de e-mail e senha só ao pedir', () => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('#email')).toBeNull();

    (el.querySelector('.login__email') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('#email')).not.toBeNull();
    expect(el.querySelector('#senha')).not.toBeNull();
    expect(el.querySelector('.login__email')?.getAttribute('aria-expanded')).toBe('true');
  });

  it('explica a falta de vínculo e permite tentar de novo', async () => {

    TestBed.inject(ActivatedRoute).snapshot.queryParams = { microsoft: 'sucesso' };
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    http.expectOne('/api/auth/sso/sessao').flush(null, { status: 403, statusText: 'Forbidden' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role=alert]').textContent).toContain('cadastro ativo');
    expect(fixture.nativeElement.querySelector('.entrar-microsoft').hasAttribute('aria-disabled')).toBe(false);
    expect(TestBed.inject(Router).navigate).not.toHaveBeenCalled();
  });
});
