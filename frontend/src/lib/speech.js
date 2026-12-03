// Prononciation via la synthese vocale du navigateur (aucun fichier audio a heberger).
export const speechSupported = typeof window !== 'undefined' && 'speechSynthesis' in window;

function pickVoice() {
  const voices = window.speechSynthesis.getVoices();
  return (
    voices.find((v) => v.lang.toLowerCase().replace('_', '-').startsWith('ar-ma')) ??
    voices.find((v) => v.lang.toLowerCase().startsWith('ar')) ??
    null
  );
}

/** Lit un texte arabe. Retourne false si le navigateur ne sait pas parler. */
export function speak(text) {
  if (!speechSupported || !text) return false;
  const synth = window.speechSynthesis;
  synth.cancel();
  const utterance = new SpeechSynthesisUtterance(text);
  const voice = pickVoice();
  if (voice) {
    utterance.voice = voice;
    utterance.lang = voice.lang;
  } else {
    utterance.lang = 'ar';
  }
  utterance.rate = 0.85;
  synth.speak(utterance);
  return true;
}
