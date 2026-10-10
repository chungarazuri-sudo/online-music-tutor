import { Injectable } from '@angular/core';
import { Tutor } from '../models/tutor';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class TutorService extends CrudService<Tutor> {
  constructor() {
    super('tutors');
  }
}
