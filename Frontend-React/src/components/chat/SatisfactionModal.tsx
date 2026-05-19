import { createPortal } from 'react-dom'
import './SatisfactionModal.css'

interface Props {
  hitoNombre: string
  onAprobar: () => void
  onAjustar: () => void
  onClose: () => void
}

export default function SatisfactionModal({ hitoNombre, onAprobar, onAjustar, onClose }: Props) {
  return createPortal(
    <div className="satisfaction-wrapper">
      <div className="satisfaction animate-popIn">
        <button className="satisfaction__close" onClick={onClose}>
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
            <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
          </svg>
        </button>

        <div className="satisfaction__icon">
          <div className="satisfaction__check">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
              <path d="M5 13L9 17L19 7" stroke="white" strokeWidth="2.5" strokeLinecap="round"/>
            </svg>
          </div>
          <div className="satisfaction__sparkle satisfaction__sparkle--1">✦</div>
          <div className="satisfaction__sparkle satisfaction__sparkle--2">✦</div>
        </div>

        <h3 className="satisfaction__title">¡Hito completado!</h3>
        <p className="satisfaction__name">{hitoNombre}</p>
        <p className="satisfaction__desc">
          Obtén insights claros sobre tu negocio y tus clientes ideales.
        </p>

        <div className="satisfaction__actions">
          <button className="satisfaction__btn satisfaction__btn--revisar" onClick={onAjustar}>
            Revisar
          </button>
          <button className="satisfaction__btn satisfaction__btn--continuar" onClick={onAprobar}>
            Continuar
          </button>
        </div>
      </div>
    </div>,
    document.body
  )
}