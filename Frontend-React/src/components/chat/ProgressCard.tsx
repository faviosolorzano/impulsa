import './ProgressCard.css'

interface Props {
  progreso: number
  hitosCompletados: number
  hitoActual: number
}

export default function ProgressCard({ progreso, hitosCompletados }: Props) {
  const circumference = 2 * Math.PI * 45
  const offset = circumference - (progreso / 100) * circumference

  return (
    <div className="progress-card">
      <h3 className="progress-card__title">Tu progreso</h3>
      <div className="progress-card__ring">
        <svg width="110" height="110" viewBox="0 0 110 110">
          <circle
            cx="55" cy="55" r="45"
            fill="none"
            stroke="rgba(99,102,241,0.1)"
            strokeWidth="8"
          />
          <circle
            cx="55" cy="55" r="45"
            fill="none"
            stroke="url(#progressGrad)"
            strokeWidth="8"
            strokeLinecap="round"
            strokeDasharray={circumference}
            strokeDashoffset={offset}
            transform="rotate(-90 55 55)"
            style={{ transition: 'stroke-dashoffset 0.8s ease' }}
          />
          <defs>
            <linearGradient id="progressGrad" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor="#6366f1" />
              <stop offset="100%" stopColor="#8b5cf6" />
            </linearGradient>
          </defs>
        </svg>
        <div className="progress-card__percent">
          <span className="progress-card__num">{progreso}%</span>
        </div>
      </div>
      <p className="progress-card__label">
        {hitosCompletados} de 6 hitos completados
      </p>
    </div>
  )
}