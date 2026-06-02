import { createContext, useContext, useReducer, useEffect, type ReactNode } from 'react'
import type { Usuario, Campana, Hito, Mensaje } from '../types'

interface AuthState {
  usuario: Usuario | null
  token: string | null
  campanaActiva: Campana | null
  mensajesIniciales: Mensaje[]
  hitosIniciales: Hito[]
  isLoading: boolean
  isAuthenticated: boolean
}

type AuthAction =
  | { type: 'LOGIN'; payload: { usuario: Usuario; token: string } }
  | { type: 'LOGOUT' }
  | { type: 'SET_CAMPANA'; payload: { campana: Campana | null; mensajes?: Mensaje[]; hitos?: Hito[] } }
  | { type: 'SET_LOADING'; payload: boolean }
  | { type: 'UPDATE_HITO'; payload: number }

const initialState: AuthState = {
  usuario: null,
  token: null,
  campanaActiva: null,
  mensajesIniciales: [],
  hitosIniciales: [],
  isLoading: true,
  isAuthenticated: false,
}

function authReducer(state: AuthState, action: AuthAction): AuthState {
  switch (action.type) {
    case 'LOGIN':
      return { ...state, usuario: action.payload.usuario, token: action.payload.token, isAuthenticated: true, isLoading: false }
    case 'LOGOUT':
      return { ...initialState, isLoading: false }
    case 'SET_CAMPANA':
      return {
        ...state,
        campanaActiva: action.payload.campana,
        mensajesIniciales: action.payload.mensajes ?? [],
        hitosIniciales: action.payload.hitos ?? [],
      }
    case 'SET_LOADING':
      return { ...state, isLoading: action.payload }
    case 'UPDATE_HITO':
      if (!state.campanaActiva) return state
      return { ...state, campanaActiva: { ...state.campanaActiva, hitoActual: action.payload } }
    default:
      return state
  }
}

interface AuthContextType extends AuthState {
  login: (token: string, nombre: string, email: string, rol: string) => void
  logout: () => void
  setCampanaActiva: (campana: Campana | null, mensajes?: Mensaje[], hitos?: Hito[]) => void
  updateHitoActual: (hito: number) => void
}

const AuthContext = createContext<AuthContextType | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, dispatch] = useReducer(authReducer, initialState)

  useEffect(() => {
    const token = localStorage.getItem('token')
    const nombre = localStorage.getItem('nombre')
    const email = localStorage.getItem('email')
    const rol = localStorage.getItem('rol')
    if (token && nombre && email && rol) {
      dispatch({ type: 'LOGIN', payload: { token, usuario: { nombre, email, rol } } })
    } else {
      dispatch({ type: 'SET_LOADING', payload: false })
    }
  }, [])

  const login = (token: string, nombre: string, email: string, rol: string) => {
    localStorage.setItem('token', token)
    localStorage.setItem('nombre', nombre)
    localStorage.setItem('email', email)
    localStorage.setItem('rol', rol)
    dispatch({ type: 'LOGIN', payload: { token, usuario: { nombre, email, rol } } })
  }

  const logout = () => { localStorage.clear(); dispatch({ type: 'LOGOUT' }) }

  const setCampanaActiva = (campana: Campana | null, mensajes?: Mensaje[], hitos?: Hito[]) => {
    dispatch({ type: 'SET_CAMPANA', payload: { campana, mensajes, hitos } })
  }

  const updateHitoActual = (hito: number) => {
    dispatch({ type: 'UPDATE_HITO', payload: hito })
  }

  return (
    <AuthContext.Provider value={{ ...state, login, logout, setCampanaActiva, updateHitoActual }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}