import { useState, useEffect } from 'react'
import { useAuth } from '../../context/AuthContext'
import { campanaAPI } from '../../api'
import type { CampanaHistorial } from '../../types'
import './Sidebar.css'

function RocketIcon() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
      <path d="M12 2C12 2 7 6 7 13L11 17C11 17 11 19 9 21H15C13 19 13 17 13 17L17 13C17 6 12 2 12 2Z"
        fill="white" fillOpacity="0.95"/>
      <ellipse cx="12" cy="10" rx="2" ry="2.5" fill="#818cf8"/>
      <path d="M9 17C7 18 5 20 5 20L7 16" fill="white" fillOpacity="0.7"/>
      <path d="M15 17C17 18 19 20 19 20L17 16" fill="white" fillOpacity="0.7"/>
    </svg>
  )
}

function CheckIcon() {
  return (
    <svg width="13" height="13" viewBox="0 0 24 24" fill="none">
      <circle cx="12" cy="12" r="12" fill="#10b981"/>
      <path d="M7 12.5L10.5 16L17 9" stroke="white" strokeWidth="2.2"
        strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  )
}

export default function Sidebar() {
  const { usuario, campanaActiva, setCampanaActiva, logout } = useAuth()
  const [historial, setHistorial] = useState<CampanaHistorial[]>([])
  const [loadingId, setLoadingId] = useState<number | null>(null)

  useEffect(() => {
    campanaAPI.historial().then(setHistorial).catch(console.error)
  }, [campanaActiva?.id])

  const handleSeleccionar = async (id: number) => {
    if (campanaActiva?.id === id) return
    setLoadingId(id)
    try {
      const resumen = await campanaAPI.resumen(id)
      setCampanaActiva(resumen.campana, resumen.mensajes, resumen.hitos)
    } catch (e) {
      console.error(e)
    } finally {
      setLoadingId(null)
    }
  }

  const estadoLabel = (e: string) =>
    ({ EN_PROGRESO: 'En progreso', COMPLETADA: 'Completada', BORRADOR: 'Borrador' }[e] ?? e)

  return (
    <aside className="sidebar animate-slideLeft">
      {/* Logo */}
      <div className="sb-logo">
        <div className="sb-logo__icon"><RocketIcon /></div>
        <div className="sb-logo__text">
          <span className="sb-logo__title">IMPULSA <em>AI</em></span>
          <span className="sb-logo__sub">Tu asesor de marketing</span>
        </div>
      </div>

      {/* Nueva campaña */}
      <button className="sb-new" onClick={() => setCampanaActiva(null)}>
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
          <path d="M12 5V19M5 12H19" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round"/>
        </svg>
        Nueva campaña
        <RocketIcon />
      </button>

      {/* Lista historial */}
      <div className="sb-section">
        <p className="sb-section__label">Campañas</p>
        <div className="sb-list">
          {historial.map((c) => {
            const isActive = campanaActiva?.id === c.id
            const isLoading = loadingId === c.id
            const progreso = Math.round((c.hitosAprobados / c.totalHitos) * 100)
            return (
              <button
                key={c.id}
                className={`sb-item ${isActive ? 'sb-item--active' : ''}`}
                onClick={() => handleSeleccionar(c.id)}
                disabled={isLoading}
              >
                <div className="sb-item__icon">
                  {isLoading ? (
                    <span className="sb-item__spinner" />
                  ) : (
                    <span style={{ fontSize: 16 }}>✨</span>
                  )}
                </div>
                <div className="sb-item__info">
                  <span className="sb-item__name">{c.negocio}</span>
                  <span className="sb-item__estado">{estadoLabel(c.estado)}</span>
                  {/* Mini barra de progreso */}
                  <div className="sb-item__prog-bar">
                    <div
                      className="sb-item__prog-fill"
                      style={{ width: `${progreso}%` }}
                    />
                  </div>
                  <span className="sb-item__prog-label">
                    {c.hitosAprobados}/{c.totalHitos} hitos
                  </span>
                </div>
                <div className="sb-item__badge">
                  {c.estado === 'COMPLETADA' && <CheckIcon />}
                  {c.estado === 'EN_PROGRESO' && (
                    <span className="sb-item__dot sb-item__dot--active" />
                  )}
                  {c.estado === 'BORRADOR' && (
                    <span className="sb-item__dot sb-item__dot--draft" />
                  )}
                </div>
              </button>
            )
          })}
        </div>
      </div>

      {/* Usuario */}
      <div className="sb-user">
        <div className="sb-user__avatar">
          {usuario?.nombre?.charAt(0).toUpperCase() ?? 'U'}
        </div>
        <div className="sb-user__info">
          <span className="sb-user__name">{usuario?.nombre}</span>
          <span className="sb-user__email">{usuario?.email}</span>
        </div>
        <div className="sb-user__btns">
          <button className="sb-icon-btn" title="Configuración">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="3" stroke="currentColor" strokeWidth="1.8"/>
              <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1Z"
                stroke="currentColor" strokeWidth="1.8"/>
            </svg>
          </button>
          <button className="sb-icon-btn" title="Cerrar sesión" onClick={logout}>
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"
                stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"/>
            </svg>
          </button>
        </div>
      </div>
    </aside>
  )
}