import React, { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../lib/api';
import { FULL_SERVICE_LIST } from '../data/fullServiceCatalog';

const AppContext = createContext(null);

function mergeWithCatalog(remoteServices = []) {
  const map = new Map();
  FULL_SERVICE_LIST.forEach((item) => map.set(item.slug, item));
  remoteServices.forEach((remote) => {
    const existing = map.get(remote.slug) || {};
    map.set(remote.slug, { ...existing, ...remote });
  });
  return Array.from(map.values());
}

export function AppProvider({ children }) {
  const [user, setUser] = useState(null);
  const [quoteModalOpen, setQuoteModalOpen] = useState(false);
  const [quotePreselect, setQuotePreselect] = useState('Private Limited Company Registration');
  const [services, setServices] = useState(() => FULL_SERVICE_LIST);
  const [servicesStatus, setServicesStatus] = useState('ready');

  useEffect(() => {
    let active = true;
    api.getServices()
      .then((res) => {
        if (!active) return;
        setServices(mergeWithCatalog(res.services || []));
        setServicesStatus('ready');
      })
      .catch(() => {
        if (active) {
          setServices(FULL_SERVICE_LIST);
          setServicesStatus('ready');
        }
      });

    const token = localStorage.getItem('instatax_token');
    if (token) {
      if (token.startsWith('demo-otp:')) {
        try {
          const saved = JSON.parse(localStorage.getItem('instatax_demo_user') || 'null');
          if (saved) setUser(saved);
        } catch {
          localStorage.removeItem('instatax_token');
        }
      } else {
        api.getMe()
          .then((res) => setUser(res.user))
          .catch(() => {
            localStorage.removeItem('instatax_token');
          });
      }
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
    if (String(token).startsWith('demo-otp:')) {
      localStorage.setItem('instatax_demo_user', JSON.stringify(userObj));
    }
    setUser(userObj);
  };

  const logout = () => {
    localStorage.removeItem('instatax_token');
    localStorage.removeItem('instatax_demo_user');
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
