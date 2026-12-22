import React, { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { exchangeOAuthCode, getPostLoginRoute } from '../services/authService';
import './OAuthRedirectScreen.css';

const OAuthCallbackScreen: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  useEffect(() => {
    let cancelled = false;
    const code = new URLSearchParams(window.location.hash.replace(/^#/, '')).get('code');
    const error = searchParams.get('error');

    window.history.replaceState(window.history.state, '', window.location.pathname + window.location.search);

    if (error || !code) {
      navigate(`/login?error=${encodeURIComponent(error ?? 'OAuth sign-in did not return a code')}`, { replace: true });
      return () => { cancelled = true; };
    }

    exchangeOAuthCode(code)
      .then(() => {
        if (!cancelled) navigate(getPostLoginRoute(), { replace: true });
      })
      .catch(() => {
        if (!cancelled) navigate('/login?error=OAuth+sign-in+could+not+be+completed', { replace: true });
      });

    return () => { cancelled = true; };
  }, [navigate, searchParams]);

  return (
    <div className="oauth-redirect" role="status" aria-live="polite">
      <div className="oauth-redirect__spinner" aria-hidden="true" />
      <p className="oauth-redirect__text">Completing secure sign-in…</p>
    </div>
  );
};

export default OAuthCallbackScreen;
