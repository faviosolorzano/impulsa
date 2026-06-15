import { useState } from 'react'
import { campanaAPI } from '../../api'
import type { TipoImagen } from '../../types'
import { TIPOS_IMAGEN } from '../../types'
import './ImagenGenerada.css'

interface Props {
  campanaId: number
  onClose: () => void
}

export default function ImagenGenerada({ campanaId, onClose }: Props) {
  const [tipo, setTipo] = useState<TipoImagen>('post de Instagram')
  const [imagen, setImagen] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const generar = async () => {
    setLoading(true)
    setError('')
    setImagen(null)
    try {
      const res = await campanaAPI.generarImagen(campanaId, tipo)
      setImagen(res.imagenBase64)
    } catch {
      setError('No se pudo generar la imagen. Intenta de nuevo.')
    } finally {
      setLoading(false)
    }
  }

  const descargar = () => {
    if (!imagen) return
    const a = document.createElement('a')
    a.href = `data:image/png;base64,${imagen}`
    a.download = `impulsa-${tipo.replace(/ /g, '-')}.png`
    a.click()
  }

  return (
    <div className="img-panel animate-popIn">
      <div className="img-panel__header">
        <div className="img-panel__title">
          <div className="img-panel__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <rect x="3" y="3" width="18" height="18" rx="3"
                stroke="white" strokeWidth="1.8"/>
              <circle cx="8.5" cy="8.5" r="1.5" fill="white"/>
              <path d="M21 15l-5-5L5 21" stroke="white" strokeWidth="1.8" strokeLinecap="round"/>
            </svg>
          </div>
          Generar imagen con IA
        </div>
        <button className="img-panel__close" onClick={onClose}>
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
            <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
          </svg>
        </button>
      </div>

      <div className="img-panel__body">
        {/* Selector de tipo */}
        <p className="img-panel__label">Tipo de imagen</p>
        <div className="img-panel__tipos">
          {TIPOS_IMAGEN.map((t) => (
            <button
              key={t}
              className={`img-panel__tipo ${tipo === t ? 'active' : ''}`}
              onClick={() => setTipo(t)}
            >
              {t}
            </button>
          ))}
        </div>

        {/* Botón generar */}
        <button
          className="img-panel__btn"
          onClick={generar}
          disabled={loading}
        >
          {loading ? (
            <><span className="img-panel__spinner" /> Generando...</>
          ) : (
            <>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
                  fill="currentColor"/>
              </svg>
              Generar imagen
            </>
          )}
        </button>

        {error && <p className="img-panel__error">{error}</p>}

        {/* Imagen resultante */}
        {imagen && !loading && (
          <div className="img-panel__result animate-fadeIn">
            <img
              src={`data:image/png;base64,${imagen}`}
              alt={`${tipo} generado por IA`}
              className="img-panel__img"
            />
            <button className="img-panel__download" onClick={descargar}>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3"
                  stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
              </svg>
              Descargar imagen
            </button>
          </div>
        )}
      </div>
    </div>
  )
}