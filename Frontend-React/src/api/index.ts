const BASE_URL = '/api'

function getToken(): string | null {
  return localStorage.getItem('token')
}

function getHeaders(auth = true): Record<string, string> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (auth) {
    const token = getToken()
    if (token) headers['Authorization'] = `Bearer ${token}`
  }
  return headers
}

async function request<T>(
  method: string,
  path: string,
  body?: unknown,
  auth = true
): Promise<T> {
  const options: RequestInit = { method, headers: getHeaders(auth) }
  if (body) options.body = JSON.stringify(body)

  const res = await fetch(`${BASE_URL}${path}`, options)

  if (res.status === 401) {
    localStorage.clear()
    window.location.reload()
    throw new Error('Sesión expirada')
  }

  // 204 No Content — retorna null sin intentar parsear JSON
  if (res.status === 204) return null as T

  const data = await res.json()
  if (!res.ok) throw new Error(data.error || data.message || 'Error en la solicitud')
  return data as T
}

import type {
  AuthResponse,
  Campana,
  CampanaHistorial,
  CampanaResumen,
  CompetenciaResponse,
  CrearNegocioRequest,
  Hito,
  ImagenResponse,
  Mensaje,
  Negocio,
  TipoImagen,
} from '../types'

export const authAPI = {
  login: (email: string, password: string) =>
    request<AuthResponse>('POST', '/auth/login', { email, password }, false),
  registro: (nombre: string, email: string, password: string) =>
    request<AuthResponse>('POST', '/auth/registro', { nombre, email, password }, false),
}

export const negocioAPI = {
  crear: (data: CrearNegocioRequest) =>
    request<Negocio>('POST', '/negocio', data),
  listar: () => request<Negocio[]>('GET', '/negocio'),
  obtener: (id: number) => request<Negocio>('GET', `/negocio/${id}`),
  actualizar: (id: number, data: Partial<CrearNegocioRequest>) =>
    request<Negocio>('PUT', `/negocio/${id}`, data),
}

export const campanaAPI = {
  iniciar: (negocioId: number, nombre: string) =>
    request<Campana>('POST', '/campana/iniciar', { negocioId, nombre }),
  enviarMensaje: (campanaId: number, mensaje: string) =>
    request<{ respuesta: string }>('POST', `/campana/${campanaId}/mensaje`, { mensaje }),
  aprobarHito: (campanaId: number) =>
    request<{ respuesta: string }>('POST', `/campana/${campanaId}/aprobar`),
  enProgreso: () => request<Campana | null>('GET', '/campana/en-progreso'),
  listar: () => request<Campana[]>('GET', '/campana'),
  obtener: (id: number) => request<Campana>('GET', `/campana/${id}`),
  obtenerHitos: (id: number) => request<Hito[]>('GET', `/campana/${id}/hitos`),
  obtenerMensajes: (id: number) => request<Mensaje[]>('GET', `/campana/${id}/mensajes`),

  // Sprint 2 — nuevos
  historial: () =>
    request<CampanaHistorial[]>('GET', '/campana/historial'),
  resumen: (id: number) =>
    request<CampanaResumen>('GET', `/campana/${id}/resumen`),
  competencia: (id: number) =>
    request<CompetenciaResponse>('GET', `/campana/${id}/competencia`),
  generarImagen: (id: number, tipo: TipoImagen) =>
    request<ImagenResponse>('POST', `/campana/${id}/generar-imagen`, { tipo }),
}