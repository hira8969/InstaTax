import { initializeApp, getApps } from 'firebase/app';
import { getAuth, RecaptchaVerifier, signInWithPhoneNumber } from 'firebase/auth';

const firebaseConfig = {
  apiKey: (import.meta.env.VITE_FIREBASE_API_KEY || '').trim(),
  authDomain: (import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || '').trim(),
  projectId: (import.meta.env.VITE_FIREBASE_PROJECT_ID || '').trim(),
  storageBucket: (import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || '').trim(),
  messagingSenderId: (import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '').trim(),
  appId: (import.meta.env.VITE_FIREBASE_APP_ID || '').trim(),
};

export function isFirebaseConfigured() {
  return Boolean(firebaseConfig.apiKey && firebaseConfig.authDomain && firebaseConfig.projectId && firebaseConfig.appId);
}

function getFirebaseAuth() {
  if (!isFirebaseConfigured()) {
    throw new Error('Firebase Web config is missing. Set VITE_FIREBASE_* environment variables.');
  }
  const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
  return getAuth(app);
}

let recaptchaInstance = null;

export function clearRecaptcha() {
  if (recaptchaInstance) {
    try {
      recaptchaInstance.clear();
    } catch {
      // ignore cleanup errors
    }
    recaptchaInstance = null;
  }
}

export async function sendFirebasePhoneOtp(e164Phone, containerId = 'firebase-recaptcha-container') {
  const auth = getFirebaseAuth();
  clearRecaptcha();
  recaptchaInstance = new RecaptchaVerifier(auth, containerId, {
    size: 'invisible',
  });
  await recaptchaInstance.render();
  return signInWithPhoneNumber(auth, e164Phone, recaptchaInstance);
}

export async function verifyFirebasePhoneOtp(confirmationResult, otpCode) {
  if (!confirmationResult) {
    throw new Error('OTP session expired. Please request a new code.');
  }
  const credential = await confirmationResult.confirm(otpCode);
  return credential.user.getIdToken(true);
}

