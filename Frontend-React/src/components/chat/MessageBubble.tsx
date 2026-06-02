import type { Mensaje } from '../../types'
import './MessageBubble.css'

interface Props {
  mensaje: Mensaje
}

function formatTime(iso: string) {
  return new Date(iso).toLocaleTimeString('es-PE', {
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatContent(text: string) {
  return text
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/\n/g, '<br/>')
}

export default function MessageBubble({ mensaje }: Props) {
  const isUser = mensaje.rol === 'USUARIO'

  return (
    <div className={`msg ${isUser ? 'msg--user' : 'msg--ai'} animate-fadeIn`}>
      {!isUser && (
        <div className="msg__avatar">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
            <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
              fill="white"/>
          </svg>
        </div>
      )}

      <div className="msg__content">
        <div
          className="msg__bubble"
          dangerouslySetInnerHTML={{ __html: formatContent(mensaje.contenido) }}
        />
        <div className="msg__meta">
          <span className="msg__time">{formatTime(mensaje.createdAt)}</span>
          {isUser && (
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
              <path d="M20 6L9 17L4 12" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
            </svg>
          )}
        </div>
      </div>
    </div>
  )
}