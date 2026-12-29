import { HttpClient } from '@angular/common/http';
import { forkJoin, map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UsuarioAdminResumo } from './auth.service';

interface Funcionario {
  objectId: string;
  nome: string;
  email: string;
}

// A consulta não cria usuários. A operação de escrita envia somente o identificador selecionado.
export function incluirDiretorio<T>(http: HttpClient, locais: Observable<readonly T[]>, termo: string) {
  const externos = http.get<Funcionario[]>(environment.apiUrl + '/admin/funcionarios', { params: { termo } });
  return forkJoin([locais, externos]).pipe(map(([usuarios, funcionarios]) => [
    ...usuarios,
    ...funcionarios.map((f): UsuarioAdminResumo => ({
      id: f.objectId, nome: f.nome, email: f.email, perfil: 'USUARIO', ativo: true,
    })),
  ]));
}
