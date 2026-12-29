import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const LoginGuard: CanActivateFn = async (route: ActivatedRouteSnapshot) => {
  // O retorno Microsoft precisa trocar a sessão temporária mesmo se houver JWT antigo.
  if (route.queryParamMap.get('microsoft') === 'sucesso') return true;
  const auth = inject(AuthService);
  const router = inject(Router);
  return await auth.restaurarSessaoSeValida() ? router.createUrlTree([auth.usuario()?.perfil === 'ADMIN' ? '/admin/mesas' : '/mapa']) : true;
};
