import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { authAPI } from '../api'
import './LoginPage.css'

export default function LoginPage() {
  const { login } = useAuth()
  const [isLogin, setIsLogin] = useState(true)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const [form, setForm] = useState({
    nombre: '',
    email: '',
    password: '',
  })

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setError('')
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    setError('')

    try {
      if (isLogin) {
        const res = await authAPI.login(form.email, form.password)
        login(res.token, res.nombre, res.email, res.rol)
      } else {
        if (!form.nombre.trim()) {
          setError('El nombre es requerido')
          setLoading(false)
          return
        }
        const res = await authAPI.registro(form.nombre, form.email, form.password)
        login(res.token, res.nombre, res.email, res.rol)
      }
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Error al conectar con el servidor')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-bg">
      <div className="login-orb login-orb--1" />
      <div className="login-orb login-orb--2" />
      <div className="login-orb login-orb--3" />

      <div className="login-card animate-popIn">
        {/* Logo */}
        <div className="login-logo__icon">
          <svg width="26" height="26" viewBox="0 0 24 24" fill="none">
            <path d="M12 2C12 2 7 6 7 13L11 17C11 17 11 19 9 21H15C13 19 13 17 13 17L17 13C17 6 12 2 12 2Z"
              fill="white" fillOpacity="0.95"/>
            <ellipse cx="12" cy="10" rx="2" ry="2.5" fill="#818cf8"/>
            <path d="M9 17C7 18 5 20 5 20L7 16" fill="white" fillOpacity="0.7"/>
            <path d="M15 17C17 18 19 20 19 20L17 16" fill="white" fillOpacity="0.7"/>
          </svg>
        </div>

        {/* Toggle */}
        <div className="login-toggle">
          <button
            className={`login-toggle__btn ${isLogin ? 'active' : ''}`}
            onClick={() => { setIsLogin(true); setError('') }}
          >
            Iniciar sesión
          </button>
          <button
            className={`login-toggle__btn ${!isLogin ? 'active' : ''}`}
            onClick={() => { setIsLogin(false); setError('') }}
          >
            Registrarse
          </button>
        </div>

        {/* Form */}
        <form className="login-form" onSubmit={handleSubmit}>
          {!isLogin && (
            <div className="login-field animate-fadeIn">
              <label>Nombre completo</label>
              <input
                type="text"
                name="nombre"
                placeholder="¿Cómo te llamas?"
                value={form.nombre}
                onChange={handleChange}
                required={!isLogin}
              />
            </div>
          )}

          <div className="login-field">
            <label>Correo electrónico</label>
            <input
              type="email"
              name="email"
              placeholder="tu@email.com"
              value={form.email}
              onChange={handleChange}
              required
            />
          </div>

          <div className="login-field">
            <label>Contraseña</label>
            <input
              type="password"
              name="password"
              placeholder="••••••••"
              value={form.password}
              onChange={handleChange}
              required
            />
          </div>

          {error && (
            <div className="login-error animate-fadeIn">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="2"/>
                <line x1="12" y1="8" x2="12" y2="12" stroke="currentColor" strokeWidth="2"/>
                <line x1="12" y1="16" x2="12.01" y2="16" stroke="currentColor" strokeWidth="2"/>
              </svg>
              {error}
            </div>
          )}

          <button
            type="submit"
            className="login-btn"
            disabled={loading}
          >
            {loading ? (
              <span className="login-btn__spinner" />
            ) : (
              <>
                {isLogin ? 'Entrar' : 'Crear cuenta'}
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M5 12H19M19 12L12 5M19 12L12 19" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                </svg>
              </>
            )}
          </button>
        </form>

        <p className="login-footer">
          Impulsa AI · Marketing inteligente para tu negocio
        </p>
      </div>
    </div>
  )
}