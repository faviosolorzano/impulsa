import type { Hito } from '../../types'
import { HITOS_NOMBRES } from '../../types'
import './HitoProgress.css'

interface Props {
  hitoActual: number
  hitos: Hito[]
}

export default function HitoProgress({ hitoActual, hitos }: Props) {
  const getEstado = (num: number) => {
    const hito = hitos.find((h) => h.numeroHito === num)
    if (hito?.aprobadoPorUsuario) return 'done'
    if (num === hitoActual) return 'active'
    return 'pending'
  }

  return (
    <div className="hito-progress">
      {HITOS_NOMBRES.map((nombre, i) => {
        const num = i + 1
        const estado = getEstado(num)
        return (
          <div key={num} className={`hito-item hito-item--${estado}`}>
            <div className="hito-item__num">
              {estado === 'done' ? (
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                  <path d="M5 13L9 17L19 7" stroke="white" strokeWidth="2.5" strokeLinecap="round"/>
                </svg>
              ) : num}
            </div>
            <div className="hito-item__info">
              <span className="hito-item__name">{nombre}</span>
              {estado === 'active' && <span className="hito-item__tag">Actual</span>}
            </div>
            {num < 6 && <div className="hito-item__line" />}
          </div>
        )
      })}
    </div>
  )
}