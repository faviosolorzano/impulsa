import { useState, useEffect, useRef, useCallback } from 'react'
import { useAuth } from '../context/AuthContext'
import { campanaAPI } from '../api'
import type { Mensaje, Hito } from '../types'
import { HITOS_NOMBRES, HITOS_DESCRIPCIONES } from '../types'
import Sidebar from '../components/sidebar/Sidebar'
import HitoProgress from '../components/chat/HitoProgress'
import MessageBubble from '../components/chat/MessageBubble'
import SatisfactionModal from '../components/chat/SatisfactionModal'
import ProgressCard from '../components/chat/ProgressCard'
import './ChatPage.css'

export default function ChatPage() {
  const { campanaActiva, updateHitoActual } = useAuth()
  const [mensajes, setMensajes] = useState<Mensaje[]>([])
  const [hitos, setHitos] = useState<Hito[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingChat, setLoadingChat] = useState(true)
  const [showSatisfaction, setShowSatisfaction] = useState(false)
  const messagesEndRef = useRef<HTMLDivElement>(null)
  const inputRef = useRef<HTMLTextAreaElement>(null)

  const campanaId = campanaActiva?.id

  const scrollToBottom = useCallback(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [])

  // Cargar historial de mensajes e hitos
  useEffect(() => {
    if (!campanaId) return
    const load = async () => {
      try {
        const [msgs, hts] = await Promise.all([
          campanaAPI.obtenerMensajes(campanaId),
          campanaAPI.obtenerHitos(campanaId),
        ])
        const visibles = msgs.filter((m) => !m.esInterno)
        setMensajes(visibles)
        setHitos(hts)
      } catch (e) {
        console.error(e)
      } finally {
        setLoadingChat(false)
      }
    }
    load()
  }, [campanaId])

  useEffect(() => {
    scrollToBottom()
  }, [mensajes, loading])

  // Detectar si la IA detectó hito completo
  const detectarHitoCompleto = (texto: string) => {
    return (
      texto.toLowerCase().includes('¿estás satisfecho') ||
      texto.toLowerCase().includes('estas satisfecho') ||
      texto.toLowerCase().includes('¿deseas continuar') ||
      texto.toLowerCase().includes('hito completado') ||
      texto.toLowerCase().includes('[hito_completo]')
    )
  }

  const handleSend = async () => {
    if (!input.trim() || loading || !campanaId) return

    const userMsg: Mensaje = {
      id: Date.now(),
      rol: 'USER',
      contenido: input.trim(),
      esInterno: false,
      createdAt: new Date().toISOString(),
    }

    setMensajes((prev) => [...prev, userMsg])
    setInput('')
    setLoading(true)

    try {
      const res = await campanaAPI.enviarMensaje(campanaId, userMsg.contenido)
      const aiMsg: Mensaje = {
        id: Date.now() + 1,
        rol: 'ASSISTANT',
        contenido: res.respuesta,
        esInterno: false,
        createdAt: new Date().toISOString(),
      }
      setMensajes((prev) => [...prev, aiMsg])

      if (detectarHitoCompleto(res.respuesta)) {
        setTimeout(() => setShowSatisfaction(true), 800)
      }
    } catch (err) {
      const errMsg: Mensaje = {
        id: Date.now() + 1,
        rol: 'ASSISTANT',
        contenido: 'Hubo un error al procesar tu mensaje. Intenta de nuevo.',
        esInterno: false,
        createdAt: new Date().toISOString(),
      }
      setMensajes((prev) => [...prev, errMsg])
    } finally {
      setLoading(false)
      inputRef.current?.focus()
    }
  }

  const handleAprobar = async () => {
    if (!campanaId) return
    setShowSatisfaction(false)
    setLoading(true)
    try {
      const res = await campanaAPI.aprobarHito(campanaId)
      const aiMsg: Mensaje = {
        id: Date.now(),
        rol: 'ASSISTANT',
        contenido: res.respuesta,
        esInterno: false,
        createdAt: new Date().toISOString(),
      }
      setMensajes((prev) => [...prev, aiMsg])
      // Actualizar hitos
      const hts = await campanaAPI.obtenerHitos(campanaId)
      setHitos(hts)
      const hitoActual = hts.find((h) => h.estado === 'EN_PROGRESO')
      if (hitoActual) updateHitoActual(hitoActual.numeroHito)
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  const handleAjustar = () => {
    setShowSatisfaction(false)
    const msg: Mensaje = {
      id: Date.now(),
      rol: 'ASSISTANT',
      contenido: 'Por supuesto, dime qué te gustaría ajustar y lo perfeccionamos juntos. 🎯',
      esInterno: false,
      createdAt: new Date().toISOString(),
    }
    setMensajes((prev) => [...prev, msg])
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  const hitoActualNum = campanaActiva?.hitoActual ?? 1
  const hitosCompletados = hitos.filter((h) => h.aprobadoPorUsuario).length
  const progreso = Math.round((hitosCompletados / 6) * 100)

  return (
    <div className="chat-layout">
      {/* Sidebar */}
      <Sidebar />

      {/* Main */}
      <div className="chat-main">
        {/* Top bar */}
        <div className="chat-topbar">
          <div className="chat-topbar__left">
            <h1 className="chat-topbar__title">
              {campanaActiva?.negocio?.nombre ?? 'Mi Campaña'}
            </h1>
            <div className="chat-topbar__meta">
              <span className="chat-topbar__status">
                <span className="status-dot" />
                Campaña en progreso
              </span>
              <span className="chat-topbar__sep">•</span>
              <span>Hito {hitoActualNum} de 6</span>
            </div>
          </div>
          <div className="chat-topbar__actions">
            <button className="chat-topbar__btn" title="IA">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
                  stroke="currentColor" strokeWidth="1.5" fill="none"/>
              </svg>
            </button>
            <button className="chat-topbar__btn" title="Notificaciones">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9M13.73 21a2 2 0 0 1-3.46 0"
                  stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/>
              </svg>
              <span className="chat-topbar__notif-dot" />
            </button>
          </div>
        </div>

        {/* Hito progress bar */}
        <HitoProgress hitoActual={hitoActualNum} hitos={hitos} />

        {/* Content area */}
        <div className="chat-content">
          {/* Messages */}
          <div className="chat-messages-wrap">
            {loadingChat ? (
              <div className="chat-loading">
                <div className="chat-loading__spinner" />
                <p>Cargando conversación...</p>
              </div>
            ) : (
              <div className="chat-messages">
                {mensajes.map((msg) => (
                  <MessageBubble key={msg.id} mensaje={msg} />
                ))}
                {loading && (
                  <div className="chat-typing animate-fadeIn">
                    <div className="chat-typing__avatar">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                        <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
                          fill="white"/>
                      </svg>
                    </div>
                    <div className="chat-typing__bubble">
                      <span className="chat-typing__text">Analizando tu información</span>
                      <div className="chat-typing__dots">
                        <span /><span /><span />
                      </div>
                    </div>
                  </div>
                )}
                <div ref={messagesEndRef} />
              </div>
            )}
          </div>

          {/* Right panel */}
          <div className="chat-panel">
            <ProgressCard
              progreso={progreso}
              hitosCompletados={hitosCompletados}
              hitoActual={hitoActualNum}
            />
            {showSatisfaction && (
              <SatisfactionModal
                hitoNombre={HITOS_DESCRIPCIONES[hitoActualNum - 1]}
                onAprobar={handleAprobar}
                onAjustar={handleAjustar}
                onClose={() => setShowSatisfaction(false)}
              />
            )}
            {!showSatisfaction && (
              <div className="chat-tip animate-fadeIn">
                <div className="chat-tip__icon">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
                      stroke="currentColor" strokeWidth="1.5"/>
                  </svg>
                  Impulsa Tip
                </div>
                <p>Mientras más detalles me des, más preciso y personalizado será tu plan de marketing.</p>
              </div>
            )}
          </div>
        </div>

        {/* Input */}
        <div className="chat-input-bar">
          <div className="chat-input-wrap">
            <button className="chat-input__attach">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                <path d="M21.44 11.05L12.25 20.24a6 6 0 0 1-8.49-8.49L14.7 2.81a4 4 0 0 1 5.66 5.66L9.41 19.41A2 2 0 0 1 6.59 16.59L16.17 7"
                  stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/>
              </svg>
            </button>
            <textarea
              ref={inputRef}
              className="chat-input"
              placeholder="Escribe tu mensaje aquí..."
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={handleKeyDown}
              rows={1}
              disabled={loading}
            />
            <button className="chat-input__ai-btn" title="IA">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
                  stroke="currentColor" strokeWidth="1.5"/>
              </svg>
            </button>
            <button
              className="chat-input__send"
              onClick={handleSend}
              disabled={loading || !input.trim()}
            >
              {loading ? (
                <span className="send-spinner" />
              ) : (
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M22 2L11 13M22 2L15 22L11 13M22 2L2 9L11 13"
                    stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                </svg>
              )}
            </button>
          </div>
          <p className="chat-input__disclaimer">
            Impulsa AI puede cometer errores. Verifica la información importante.
          </p>
        </div>
      </div>

      {showSatisfaction && (
        <div className="chat-overlay" onClick={() => setShowSatisfaction(false)} />
      )}
    </div>
  )
}