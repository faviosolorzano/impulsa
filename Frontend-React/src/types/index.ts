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

// HISTORIAL (nuevo Sprint 2 - HU-12)
export interface CampanaHistorial {
  id: number
  nombre: string
  estado: EstadoCampana
  hitoActual: number
  hitosAprobados: number
  totalHitos: number
  negocio: string
  creadoEn: string
}

// RESUMEN (nuevo Sprint 2 - HU-12)
export interface CampanaResumen {
  campana: Campana
  hitos: Hito[]
  mensajes: Mensaje[]
  totalMensajes: number
  hitosAprobados: number
}

// HITO
export type EstadoHito = 'PENDIENTE' | 'EN_PROGRESO' | 'APROBADO'

export interface Hito {
  id: number
  numeroHito: number
  nombreHito: string
  contenido: string
  estado: EstadoHito
  aprobadoPorUsuario: boolean
  iteraciones: number
}

// MENSAJE — rol ahora es USUARIO o IA (según backend Sprint 2)
export type RolMensaje = 'USUARIO' | 'IA'

export interface Mensaje {
  id: number
  rol: RolMensaje
  contenido: string
  esInterno: boolean
  hitoNumero?: number
  createdAt: string
}

// COMPETENCIA (nuevo Sprint 2 - HU-13)
export interface CompetenciaResponse {
  analisis: string
}

// IMAGEN IA (nuevo Sprint 2 - HU-14)
export type TipoImagen =
  | 'post de Instagram'
  | 'historia de Instagram'
  | 'poster publicitario'
  | 'banner Facebook'

export interface ImagenResponse {
  imagenBase64: string
  tipo: string
  negocio: string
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

export const TIPOS_IMAGEN: TipoImagen[] = [
  'post de Instagram',
  'historia de Instagram',
  'poster publicitario',
  'banner Facebook',
]