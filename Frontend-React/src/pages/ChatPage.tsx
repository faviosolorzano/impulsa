import { useState, useEffect, useRef, useCallback } from 'react'
import { useAuth } from '../context/AuthContext'
import { campanaAPI } from '../api'
import type { Mensaje, Hito } from '../types'
import { HITOS_DESCRIPCIONES } from '../types'
import Sidebar from '../components/sidebar/Sidebar'
import HitoProgress from '../components/chat/HitoProgress'
import MessageBubble from '../components/chat/MessageBubble'
import SatisfactionModal from '../components/chat/SatisfactionModal'
import ProgressCard from '../components/chat/ProgressCard'
import CompetenciaPanel from '../components/chat/CompetenciaPanel'
import ImagenGenerada from '../components/chat/ImagenGenerada'
import './ChatPage.css'

function RocketIcon({ size = 16 }: { size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none">
      <path d="M12 2C12 2 7 6 7 13L11 17C11 17 11 19 9 21H15C13 19 13 17 13 17L17 13C17 6 12 2 12 2Z"
        fill="currentColor" fillOpacity="0.9"/>
      <ellipse cx="12" cy="10" rx="1.8" ry="2.2" fill="white" fillOpacity="0.6"/>
      <path d="M9 17C7 18 5 20 5 20L7 16" fill="currentColor" fillOpacity="0.6"/>
      <path d="M15 17C17 18 19 20 19 20L17 16" fill="currentColor" fillOpacity="0.6"/>
    </svg>
  )
}

export default function ChatPage() {
  const { campanaActiva, mensajesIniciales, hitosIniciales, updateHitoActual } = useAuth()
  const [mensajes, setMensajes] = useState<Mensaje[]>([])
  const [hitos, setHitos] = useState<Hito[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingChat, setLoadingChat] = useState(true)
  const [showSatisfaction, setShowSatisfaction] = useState(false)
  const [showCompetencia, setShowCompetencia] = useState(false)
  const [showImagen, setShowImagen] = useState(false)
  const messagesEndRef = useRef<HTMLDivElement>(null)
  const inputRef = useRef<HTMLTextAreaElement>(null)
  const campanaId = campanaActiva?.id

  const scrollToBottom = useCallback(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [])

  // Cargar mensajes e hitos — si vienen del resumen (sidebar) los usa directo
  useEffect(() => {
    if (!campanaId) return
    setLoadingChat(true)

    if (mensajesIniciales.length > 0 || hitosIniciales.length > 0) {
      setMensajes(mensajesIniciales.filter(m => !m.esInterno))
      setHitos(hitosIniciales)
      setLoadingChat(false)
      return
    }

    const load = async () => {
      try {
        const [msgs, hts] = await Promise.all([
          campanaAPI.obtenerMensajes(campanaId),
          campanaAPI.obtenerHitos(campanaId),
        ])
        setMensajes(msgs.filter(m => !m.esInterno))
        setHitos(hts)
      } catch (e) {
        console.error(e)
      } finally {
        setLoadingChat(false)
      }
    }
    load()
  }, [campanaId])

  useEffect(() => { scrollToBottom() }, [mensajes, loading, scrollToBottom])

  // Cerrar paneles al cambiar campaña
  useEffect(() => {
    setShowCompetencia(false)
    setShowImagen(false)
    setShowSatisfaction(false)
  }, [campanaId])

  const detectarHitoCompleto = (texto: string) => {
    const t = texto.toLowerCase()
    return (
      t.includes('¿estás satisfecho') ||
      t.includes('estas satisfecho') ||
      t.includes('¿deseas continuar') ||
      t.includes('hito completado') ||
      t.includes('[hito_completo]') ||
      t.includes('satisfecho con') ||
      t.includes('listo para avanzar')
    )
  }

  const handleSend = async () => {
    if (!input.trim() || loading || !campanaId) return
    const texto = input.trim()
    const userMsg: Mensaje = {
      id: Date.now(), rol: 'USUARIO', contenido: texto,
      esInterno: false, createdAt: new Date().toISOString(),
    }
    setMensajes(prev => [...prev, userMsg])
    setInput('')
    setLoading(true)
    try {
      const res = await campanaAPI.enviarMensaje(campanaId, texto)
      const aiMsg: Mensaje = {
        id: Date.now() + 1, rol: 'IA', contenido: res.respuesta,
        esInterno: false, createdAt: new Date().toISOString(),
      }
      setMensajes(prev => [...prev, aiMsg])
      if (detectarHitoCompleto(res.respuesta)) {
        setTimeout(() => setShowSatisfaction(true), 700)
      }
    } catch {
      setMensajes(prev => [...prev, {
        id: Date.now() + 1, rol: 'IA',
        contenido: 'Hubo un error al procesar tu mensaje. Por favor intenta de nuevo.',
        esInterno: false, createdAt: new Date().toISOString(),
      }])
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
      setMensajes(prev => [...prev, {
        id: Date.now(), rol: 'IA', contenido: res.respuesta,
        esInterno: false, createdAt: new Date().toISOString(),
      }])
      const hts = await campanaAPI.obtenerHitos(campanaId)
      setHitos(hts)
      const enProgreso = hts.find(h => h.estado === 'EN_PROGRESO')
      if (enProgreso) updateHitoActual(enProgreso.numeroHito)
    } catch (e) { console.error(e) }
    finally { setLoading(false) }
  }

  const handleAjustar = () => {
    setShowSatisfaction(false)
    setMensajes(prev => [...prev, {
      id: Date.now(), rol: 'IA',
      contenido: 'Por supuesto, dime qué te gustaría ajustar y lo perfeccionamos juntos. 🎯',
      esInterno: false, createdAt: new Date().toISOString(),
    }])
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleSend() }
  }

  const handleInput = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    setInput(e.target.value)
    e.target.style.height = 'auto'
    e.target.style.height = Math.min(e.target.scrollHeight, 120) + 'px'
  }

  const hitoActualNum = campanaActiva?.hitoActual ?? 1
  const hitosCompletados = hitos.filter(h => h.aprobadoPorUsuario).length
  const progreso = Math.round((hitosCompletados / 6) * 100)
  const estaEnHito5 = hitoActualNum === 5

  // Panel derecho: qué mostrar
  const panelActivo = showImagen ? 'imagen' : showCompetencia ? 'competencia' : 'default'

  return (
    <div className="chat-layout">
      <Sidebar />

      <div className="chat-main">
        {/* Topbar */}
        <div className="chat-topbar">
          <div className="chat-topbar__left">
            <h1 className="chat-topbar__title">
              {campanaActiva?.negocio?.nombre ?? campanaActiva?.nombre ?? 'Mi Campaña'}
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
            {/* Botón análisis competencia */}
            <button
              className={`chat-topbar__btn ${showCompetencia ? 'active' : ''}`}
              title="Análisis de competencia"
              onClick={() => { setShowCompetencia(v => !v); setShowImagen(false) }}
            >
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none">
                <path d="M18 20V10M12 20V4M6 20v-6"
                  stroke="currentColor" strokeWidth="1.6" strokeLinecap="round"/>
              </svg>
            </button>
            {/* Botón generar imagen — solo en hito 5 */}
            {estaEnHito5 && (
              <button
                className={`chat-topbar__btn chat-topbar__btn--imagen ${showImagen ? 'active' : ''}`}
                title="Generar imagen con IA"
                onClick={() => { setShowImagen(v => !v); setShowCompetencia(false) }}
              >
                <svg width="17" height="17" viewBox="0 0 24 24" fill="none">
                  <rect x="3" y="3" width="18" height="18" rx="3"
                    stroke="currentColor" strokeWidth="1.6"/>
                  <circle cx="8.5" cy="8.5" r="1.5" fill="currentColor"/>
                  <path d="M21 15l-5-5L5 21"
                    stroke="currentColor" strokeWidth="1.6" strokeLinecap="round"/>
                </svg>
              </button>
            )}
            <button className="chat-topbar__btn" title="Impulsa AI">
              <RocketIcon size={17} />
            </button>
            <button className="chat-topbar__btn" title="Notificaciones">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9M13.73 21a2 2 0 0 1-3.46 0"
                  stroke="currentColor" strokeWidth="1.6" strokeLinecap="round"/>
              </svg>
              <span className="chat-topbar__notif-dot" />
            </button>
          </div>
        </div>

        {/* Hito progress */}
        <HitoProgress hitoActual={hitoActualNum} hitos={hitos} />

        {/* Content */}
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
                {mensajes.map(msg => (
                  <MessageBubble key={msg.id} mensaje={msg} />
                ))}
                {loading && (
                  <div className="chat-typing animate-fadeIn">
                    <div className="chat-typing__avatar">
                      <RocketIcon size={15} />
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

            {panelActivo === 'competencia' && campanaId && (
              <CompetenciaPanel
                campanaId={campanaId}
                onClose={() => setShowCompetencia(false)}
              />
            )}

            {panelActivo === 'imagen' && campanaId && (
              <ImagenGenerada
                campanaId={campanaId}
                onClose={() => setShowImagen(false)}
              />
            )}

            {panelActivo === 'default' && (
              <div className="chat-tip animate-fadeIn">
                <div className="chat-tip__icon">
                  <RocketIcon size={14} />
                  Impulsa Tip
                </div>
                <p>Mientras más detalles me des, más preciso y personalizado será tu plan de marketing.</p>
                {estaEnHito5 && (
                  <button
                    className="chat-tip__imagen-btn"
                    onClick={() => setShowImagen(true)}
                  >
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none">
                      <rect x="3" y="3" width="18" height="18" rx="3" stroke="currentColor" strokeWidth="2"/>
                      <circle cx="8.5" cy="8.5" r="1.5" fill="currentColor"/>
                      <path d="M21 15l-5-5L5 21" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                    </svg>
                    Generar imagen con IA
                  </button>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Input */}
        <div className="chat-input-bar">
          <div className="chat-input-wrap">
            <button className="chat-input__attach" title="Adjuntar">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none">
                <path d="M21.44 11.05L12.25 20.24a6 6 0 0 1-8.49-8.49L14.7 2.81a4 4 0 0 1 5.66 5.66L9.41 19.41A2 2 0 0 1 6.59 16.59L16.17 7"
                  stroke="currentColor" strokeWidth="1.6" strokeLinecap="round"/>
              </svg>
            </button>
            <textarea
              ref={inputRef}
              className="chat-input"
              placeholder="Escribe tu mensaje aquí..."
              value={input}
              onChange={handleInput}
              onKeyDown={handleKeyDown}
              rows={1}
              disabled={loading}
            />
            <button className="chat-input__ai-btn" title="IA">
              <RocketIcon size={15} />
            </button>
            <button
              className="chat-input__send"
              onClick={handleSend}
              disabled={loading || !input.trim()}
            >
              {loading ? (
                <span className="send-spinner" />
              ) : (
                <svg width="17" height="17" viewBox="0 0 24 24" fill="none">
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

      {/* Modal satisfacción — portal */}
      {showSatisfaction && (
        <SatisfactionModal
          hitoNombre={HITOS_DESCRIPCIONES[hitoActualNum - 1]}
          onAprobar={handleAprobar}
          onAjustar={handleAjustar}
          onClose={() => setShowSatisfaction(false)}
        />
      )}
    </div>
  )
}