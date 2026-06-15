import { useEffect } from 'react'
import { useAuth, AuthProvider } from './context/AuthContext'
import LoginPage from './pages/LoginPage'
import WelcomePage from './pages/WelcomePage'
import ChatPage from './pages/ChatPage'
import { campanaAPI } from './api'

function AppRouter() {
  const { isAuthenticated, isLoading, campanaActiva, setCampanaActiva } = useAuth()

  useEffect(() => {
    if (!isAuthenticated) return
    campanaAPI.enProgreso()
      .then(async (campana) => {
        if (!campana) {
          setCampanaActiva(null)
          return
        }
        try {
          const resumen = await campanaAPI.resumen(campana.id)
          setCampanaActiva(resumen.campana, resumen.mensajes, resumen.hitos)
        } catch {
          setCampanaActiva(campana)
        }
      })
      .catch(() => setCampanaActiva(null))
  }, [isAuthenticated])

  if (isLoading) {
    return (
      <div className="app-loading">
        <div className="app-loading__spinner" />
        <p>Cargando Impulsa AI...</p>
      </div>
    )
  }

  if (!isAuthenticated) return <LoginPage />
  if (!campanaActiva) return <WelcomePage />
  return <ChatPage />
}

export default function App() {
  return (
    <AuthProvider>
      <AppRouter />
    </AuthProvider>
  )
}