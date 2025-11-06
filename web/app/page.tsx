"use client";
import { useEffect, useState } from "react";
import { auth, db, ensureAnon, onUserChanged } from "@/lib/firebase";
import { collection, onSnapshot, orderBy, query } from "firebase/firestore";

type Note = { id: string; transcript: string; summary: string; createdAt?: any };

export default function Home() {
  const [user, setUser] = useState<any>(null);
  const [notes, setNotes] = useState<Note[]>([]);

  useEffect(() => {
    const unsub = onUserChanged(async () => {
      if (!auth.currentUser) await ensureAnon();
      setUser(auth.currentUser);
    });
    return () => unsub();
  }, []);

  useEffect(() => {
    if (!user) return;
    const q = query(collection(db, `users/${user.uid}/notes`), orderBy("createdAt", "desc"));
    const unsub = onSnapshot(q, (snap) => {
      setNotes(snap.docs.map(d => ({ id: d.id, ...(d.data() as any) })));
    });
    return () => unsub();
  }, [user]);

  if (!user) return <main className="p-6">Connecting…</main>;

  return (
    <main className="p-6 max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold mb-4">Your Voice Notes</h1>
      <ul className="space-y-3">
        {notes.map(n => (
          <li key={n.id} className="border rounded p-3">
            <p className="text-sm text-gray-500">
              {n.createdAt?.toDate?.().toLocaleString?.() ?? ""}
            </p>
            <p className="font-medium mt-1">Transcript</p>
            <p className="whitespace-pre-wrap">{n.transcript}</p>
            <p className="font-medium mt-2">Summary</p>
            <p className="whitespace-pre-wrap">{n.summary}</p>
          </li>
        ))}
        {notes.length === 0 && <p>No notes yet. Open the Android app and save one.</p>}
      </ul>
    </main>
  );
}
