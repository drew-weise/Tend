import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { AuthProvider } from 'react-oidc-context'
import { UserProvider } from './contexts/UserProvider'
import './index.css'
import App from './app/App.tsx'

const cognitoAuthConfig = {
    authority: 'https://cognito-idp.us-east-2.amazonaws.com/us-east-2_rCmUkdvgz',
    client_id: "4ohfetffual4ev2tp5kfgphk5o",
    redirect_uri: window.location.origin + '/',
    response_type: 'code',
    scope: 'email openid',
    onSigninCallback: () => {
        window.history.replaceState({}, document.title, window.location.pathname)
    },
}

createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <AuthProvider {...cognitoAuthConfig}>
            <UserProvider>
                <App />
            </UserProvider>
        </AuthProvider>
    </StrictMode>,
)