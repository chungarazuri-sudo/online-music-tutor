import { Injectable } from '@angular/core';
import { Curso } from '../models/curso';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class CursoService extends CrudService<Curso> {
  constructor() {
    super('cursos');
  }
}
