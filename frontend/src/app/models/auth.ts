export type Rol = 'ADMIN' | 'USER';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  username: string;
  rol: Rol;
  /** Fecha de expiracion del token en milisegundos (epoch). */
  expiraEn: number;
}

export interface RegistroRequest {
  username: string;
  password: string;
  email: string;
}
