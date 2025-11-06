// web/src/lib/firebase.ts
import { initializeApp } from "firebase/app";
import { getFirestore } from "firebase/firestore";
import { getAuth, signInAnonymously, onAuthStateChanged } from "firebase/auth";

const firebaseConfig = {
  apiKey: "AIzaSyDG9vhBRGxV8R3O1kQBj3aKiKFDRhw2sAo",
  authDomain: "runanywhere-voice-ai-assistant.firebaseapp.com",
  projectId: "runanywhere-voice-ai-assistant",
  storageBucket: "runanywhere-voice-ai-assistant.appspot.com",
  messagingSenderId: "344207446622",
  appId: "1:344207446622:android:77f25c828df06cea70dacf"
};

const app = initializeApp(firebaseConfig);
export const db = getFirestore(app);
export const auth = getAuth(app);

// ensure the same anon user in browser session
export async function ensureAnon() {
  if (!auth.currentUser) await signInAnonymously(auth);
  return auth.currentUser!;
}

export function onUserChanged(cb: (u: any)=>void) {
  return onAuthStateChanged(auth, cb);
}
