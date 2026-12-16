export interface ClienteSolicitud {
  dni: string;
  nombres: string;
  apellidos: string;
  telefono: string | null;
  correo: string | null;
  direccion: string | null;
}

export interface Cliente extends ClienteSolicitud {
  id: number;
}
