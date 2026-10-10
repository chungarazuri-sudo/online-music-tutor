import { Injectable } from '@angular/core';
import { Instrumento } from '../models/instrumento';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class InstrumentoService extends CrudService<Instrumento> {
  constructor() {
    super('instrumentos');
  }
}
