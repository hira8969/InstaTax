import React, { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../lib/api';

const AppContext = createContext(null);

export function AppProvider({ children }) {
  const [user, setUser] = useState(null);
  const [quoteModalOpen, setQuoteModalOpen] = useState(false);
  const [quotePreselect, setQuotePreselect] = useState('Private Limited Company Registration');
  const [services, setServices] = useState([]);
  const [servicesStatus, setServicesStatus] = useState('loading');

  useEffect(() => {
    let active = true;
    api.getServices()
      .then((res) => {
        if (!active) return;
        setServices(res.services || []);
        setServicesStatus('ready');
      })
      .catch(() => { if (active) setServicesStatus('error'); });

    const token = localStorage.getItem('instatax_token');
    if (token) {
      api.getMe()
        .then((res) => setUser(res.user))
        .catch(() => {
          localStorage.removeItem('instatax_token');
        });
    }
    return () => { active = false; };
  }, []);

  const openQuoteModal = (serviceLabel = 'Private Limited Company Registration') => {
    setQuotePreselect(serviceLabel);
    setQuoteModalOpen(true);
  };

  const closeQuoteModal = () => setQuoteModalOpen(false);

  const loginSuccess = (token, userObj) => {
    localStorage.setItem('instatax_token', token);
    setUser(userObj);
  };

  const logout = () => {
    localStorage.removeItem('instatax_token');
    setUser(null);
  };

  return (
    <AppContext.Provider
      value={{
        user,
        services,
        servicesStatus,
        quoteModalOpen,
        quotePreselect,
        openQuoteModal,
        closeQuoteModal,
        loginSuccess,
        logout,
      }}
    >
      {children}
    </AppContext.Provider>
  );
}

export function useApp() {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used inside AppProvider');
  return ctx;
}
