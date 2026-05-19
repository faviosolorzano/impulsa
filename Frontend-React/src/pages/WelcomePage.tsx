import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { negocioAPI, campanaAPI } from '../api'
import './WelcomePage.css'

const INDUSTRIAS = [
  'Restaurante / Comida',
  'Moda / Ropa',
  'Belleza / Cuidado personal',
  'Tecnología',
  'Educación',
  'Salud / Bienestar',
  'Retail / Tienda',
  'Servicios profesionales',
  'Arte / Creatividad',
  'Otro',
]

export default function WelcomePage() {
  const { usuario, setCampanaActiva } = useAuth()
  const [step, setStep] = useState(1)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const [form, setForm] = useState({
    nombre: '',
    descripcion: '',
    industria: '',
    publicoObjetivo: '',
  })

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setError('')
  }

  const handleNext = () => {
    if (step === 1 && !form.nombre.trim()) {
      setError('El nombre del negocio es requerido')
      return
    }
    if (step === 2 && !form.descripcion.trim()) {
      setError('La descripción es requerida')
      return
    }
    setError('')
    setStep(step + 1)
  }

  const handleSubmit = async () => {
    if (!form.industria) {
      setError('Selecciona una industria')
      return
    }
    setLoading(true)
    setError('')
    try {
      const negocio = await negocioAPI.crear(form)
      const campana = await campanaAPI.iniciar(negocio.id, `Campaña ${form.nombre}`)
      setCampanaActiva(campana)
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Error al crear la campaña')
      setLoading(false)
    }
  }

  return (
    <div className="welcome-bg">
      <div className="welcome-orb welcome-orb--1" />
      <div className="welcome-orb welcome-orb--2" />

      <div className="welcome-card animate-popIn">
        {/* Header */}
        <div className="welcome-header">
          <div className="welcome-logo">
            <div className="welcome-logo__icon">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
                <path d="M12 2C12 2 7 6 7 13L11 17C11 17 11 19 9 21H15C13 19 13 17 13 17L17 13C17 6 12 2 12 2Z"
                  fill="white" fillOpacity="0.95" />
                <ellipse cx="12" cy="10" rx="2" ry="2.5" fill="#818cf8" />
                <path d="M9 17C7 18 5 20 5 20L7 16" fill="white" fillOpacity="0.7" />
                <path d="M15 17C17 18 19 20 19 20L17 16" fill="white" fillOpacity="0.7" />
              </svg>
            </div>
            <span>IMPULSA <strong>AI</strong></span>
          </div>
          <p className="welcome-greeting">
            ¡Hola, <strong>{usuario?.nombre}</strong>! Cuéntame sobre tu negocio
          </p>
        </div>

        {/* Steps indicator */}
        <div className="welcome-steps">
          {[1, 2, 3].map((s) => (
            <div key={s} className={`welcome-step ${step >= s ? 'active' : ''} ${step > s ? 'done' : ''}`}>
              <div className="welcome-step__dot">
                {step > s ? (
                  <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                    <path d="M5 13L9 17L19 7" stroke="white" strokeWidth="2.5" strokeLinecap="round"/>
                  </svg>
                ) : s}
              </div>
              {s < 3 && <div className="welcome-step__line" />}
            </div>
          ))}
        </div>

        {/* Step content */}
        <div className="welcome-content">
          {step === 1 && (
            <div className="welcome-step-content animate-fadeIn">
              <h2>¿Cuál es el nombre de tu negocio?</h2>
              <p>Este será el nombre que usará la IA para personalizar tu campaña</p>
              <input
                type="text"
                name="nombre"
                placeholder="Ej: Panadería Artesanal Don Luis"
                value={form.nombre}
                onChange={handleChange}
                className="welcome-input"
                autoFocus
              />
            </div>
          )}

          {step === 2 && (
            <div className="welcome-step-content animate-fadeIn">
              <h2>Cuéntame sobre tu negocio</h2>
              <p>Mientras más detalles des, más personalizada será tu campaña</p>
              <textarea
                name="descripcion"
                placeholder="Ej: Tengo una panadería artesanal que ofrece panes de masa madre, pasteles y postres caseros. Mis clientes valoran lo saludable y lo artesanal..."
                value={form.descripcion}
                onChange={handleChange}
                className="welcome-textarea"
                rows={5}
              />
              <input
                type="text"
                name="publicoObjetivo"
                placeholder="¿Quién es tu público objetivo? Ej: Familias jóvenes de 25-40 años"
                value={form.publicoObjetivo}
                onChange={handleChange}
                className="welcome-input"
                style={{ marginTop: '12px' }}
              />
            </div>
          )}

          {step === 3 && (
            <div className="welcome-step-content animate-fadeIn">
              <h2>¿En qué industria estás?</h2>
              <p>Selecciona la categoría que mejor describe tu negocio</p>
              <div className="welcome-industries">
                {INDUSTRIAS.map((ind) => (
                  <button
                    key={ind}
                    className={`welcome-industry-btn ${form.industria === ind ? 'active' : ''}`}
                    onClick={() => { setForm({ ...form, industria: ind }); setError('') }}
                  >
                    {ind}
                  </button>
                ))}
              </div>
            </div>
          )}

          {error && (
            <div className="welcome-error animate-fadeIn">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="2"/>
                <line x1="12" y1="8" x2="12" y2="12" stroke="currentColor" strokeWidth="2"/>
                <line x1="12" y1="16" x2="12.01" y2="16" stroke="currentColor" strokeWidth="2"/>
              </svg>
              {error}
            </div>
          )}
        </div>

        {/* Actions */}
        <div className="welcome-actions">
          {step > 1 && (
            <button className="welcome-btn welcome-btn--back" onClick={() => setStep(step - 1)}>
              Atrás
            </button>
          )}
          {step < 3 ? (
            <button className="welcome-btn welcome-btn--next" onClick={handleNext}>
              Continuar
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                <path d="M5 12H19M19 12L12 5M19 12L12 19" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
              </svg>
            </button>
          ) : (
            <button
              className="welcome-btn welcome-btn--start"
              onClick={handleSubmit}
              disabled={loading}
            >
              {loading ? (
                <><span className="welcome-spinner" /> Creando tu campaña...</>
              ) : (
                <>
                  ¡Empezar campaña!
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                    <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" fill="currentColor"/>
                  </svg>
                </>
              )}
            </button>
          )}
        </div>
      </div>
    </div>
  )
}