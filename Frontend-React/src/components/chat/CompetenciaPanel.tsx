import { useState } from 'react'
import { campanaAPI } from '../../api'
import './CompetenciaPanel.css'

interface Props {
  campanaId: number
  onClose: () => void
}

export default function CompetenciaPanel({ campanaId, onClose }: Props) {
  const [analisis, setAnalisis] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const cargar = async () => {
    setLoading(true)
    setError('')
    try {
      const res = await campanaAPI.competencia(campanaId)
      setAnalisis(res.analisis)
    } catch {
      setError('No se pudo cargar el análisis. Intenta de nuevo.')
    } finally {
      setLoading(false)
    }
  }

  const formatAnalisis = (texto: string) => {
    return texto
      .split('\n')
      .filter(l => l.trim())
      .map((linea, i) => {
        if (/^\d+\)/.test(linea.trim())) {
          const [titulo, ...resto] = linea.split(':')
          return (
            <div key={i} className="comp-section">
              <h4 className="comp-section__title">{titulo.trim()}</h4>
              {resto.length > 0 && (
                <p className="comp-section__text">{resto.join(':').trim()}</p>
              )}
            </div>
          )
        }
        return <p key={i} className="comp-section__text">{linea}</p>
      })
  }

  return (
    <div className="comp-panel animate-slideRight">
      <div className="comp-panel__header">
        <div className="comp-panel__title">
          <div className="comp-panel__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M18 20V10M12 20V4M6 20v-6" stroke="white" strokeWidth="2" strokeLinecap="round"/>
            </svg>
          </div>
          Análisis de Competencia
        </div>
        <button className="comp-panel__close" onClick={onClose}>
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
            <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
          </svg>
        </button>
      </div>

      <div className="comp-panel__body">
        {!analisis && !loading && (
          <div className="comp-panel__empty">
            <div className="comp-panel__empty-icon">📊</div>
            <p>Obtén un análisis detallado de tu competencia generado por IA</p>
            <button className="comp-panel__btn" onClick={cargar}>
              Generar análisis
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M5 12H19M19 12L12 5M19 12L12 19"
                  stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
              </svg>
            </button>
          </div>
        )}

        {loading && (
          <div className="comp-panel__loading">
            <div className="comp-panel__spinner" />
            <p>Analizando tu competencia con IA...</p>
          </div>
        )}

        {error && (
          <div className="comp-panel__error">
            <p>{error}</p>
            <button className="comp-panel__btn comp-panel__btn--sm" onClick={cargar}>
              Reintentar
            </button>
          </div>
        )}

        {analisis && !loading && (
          <div className="comp-panel__content animate-fadeIn">
            {formatAnalisis(analisis)}
            <button className="comp-panel__btn comp-panel__btn--sm comp-panel__btn--refresh" onClick={cargar}>
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"
                  stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                <path d="M3 3v5h5" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
              </svg>
              Regenerar
            </button>
          </div>
        )}
      </div>
    </div>
  )
}