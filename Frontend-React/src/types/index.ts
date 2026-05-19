// AUTH
export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  nombre: string
  email: string
  password: string
}

export interface AuthResponse {
  token: string
  nombre: string
  email: string
  rol: string
}

// USUARIO
export interface Usuario {
  nombre: string
  email: string
  rol: string
}

// NEGOCIO
export interface Negocio {
  id: number
  nombre: string
  descripcion: string
  industria: string
  publicoObjetivo: string
}

export interface CrearNegocioRequest {
  nombre: string
  descripcion: string
  industria: string
  publicoObjetivo: string
}

// CAMPAÑA
export type EstadoCampana = 'EN_PROGRESO' | 'COMPLETADA' | 'BORRADOR'

export interface Campana {
  id: number
  nombre: string
  hitoActual: number
  estado: EstadoCampana
  createdAt: string
  negocio?: Negocio
}

// HITO
export type EstadoHito = 'PENDIENTE' | 'EN_PROGRESO' | 'COMPLETADO'

export interface Hito {
  id: number
  numeroHito: number
  nombreHito: string
  contenido: string
  estado: EstadoHito
  aprobadoPorUsuario: boolean
  iteraciones: number
}

// MENSAJE
export type RolMensaje = 'USER' | 'ASSISTANT'

export interface Mensaje {
  id: number
  rol: RolMensaje
  contenido: string
  esInterno: boolean
  createdAt: string
}

// HITOS CONFIG
export const HITOS_NOMBRES = [
  'Diagnóstico',
  'Identidad',
  'Estrategia',
  'Contenidos',
  'Publicaciones',
  'Cierre',
] as const

export const HITOS_DESCRIPCIONES = [
  'Diagnóstico del negocio y público objetivo',
  'Identidad de marca',
  'Estrategia de marketing',
  'Plan de contenidos (30 días)',
  'Publicaciones listas para usar',
  'Cierre y resumen de campaña',
] as const