import { useCallback, useEffect, useRef, useState } from 'react';

export function useSpeechRecognition() {
  const SpeechRecognition =
    typeof window !== 'undefined'
      ? window.SpeechRecognition || window.webkitSpeechRecognition
      : null;

  const isSupported = Boolean(SpeechRecognition);
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const [error, setError] = useState('');
  const recognitionRef = useRef(null);
  const timerRef = useRef(null);

  const stop = useCallback(() => {
    if (recognitionRef.current) {
      try {
        recognitionRef.current.stop();
      } catch {
        // already stopped
      }
      recognitionRef.current = null;
    }
    if (timerRef.current) {
      clearInterval(timerRef.current);
      timerRef.current = null;
    }
    setIsListening(false);
  }, []);

  const start = useCallback(() => {
    if (!isSupported) {
      setError('Speech recognition is not supported in this browser. You can type your answer instead.');
      return;
    }
    setError('');
    const recognition = new SpeechRecognition();
    recognition.continuous = true;
    recognition.interimResults = true;
    recognition.lang = 'en-US';

    let finalText = transcript;
    recognition.onresult = (event) => {
      let interim = '';
      for (let i = event.resultIndex; i < event.results.length; i++) {
        const res = event.results[i];
        if (res.isFinal) {
          finalText += (finalText ? ' ' : '') + res[0].transcript.trim();
        } else {
          interim += res[0].transcript;
        }
      }
      setTranscript((finalText + (interim ? ' ' + interim : '')).trim());
    };

    recognition.onerror = (event) => {
      if (event.error !== 'no-speech') {
        setError(`Microphone error: ${event.error}. You can continue by typing.`);
      }
      stop();
    };

    recognition.onend = () => {
      if (timerRef.current) {
        clearInterval(timerRef.current);
        timerRef.current = null;
      }
      setIsListening(false);
    };

    recognitionRef.current = recognition;
    recognition.start();
    setIsListening(true);
    setElapsedSeconds(0);
    timerRef.current = setInterval(() => {
      setElapsedSeconds((s) => s + 1);
    }, 1000);
  }, [isSupported, SpeechRecognition, transcript, stop]);

  const reset = useCallback(() => {
    stop();
    setTranscript('');
    setElapsedSeconds(0);
    setError('');
  }, [stop]);

  useEffect(() => () => stop(), [stop]);

  return {
    isSupported,
    isListening,
    transcript,
    setTranscript,
    elapsedSeconds,
    error,
    start,
    stop,
    reset,
  };
}
