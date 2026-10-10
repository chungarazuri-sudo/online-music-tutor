import { Injectable } from '@angular/core';
import { SesionAprendizaje, SesionRequest } from '../models/sesion';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class SesionService extends CrudService<SesionAprendizaje, SesionRequest> {
  constructor() {
    super('sesiones');
  }
}
