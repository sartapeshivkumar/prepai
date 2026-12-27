import { useEffect, useState } from 'react';
import { Mic, MicOff, RotateCcw, Send, Info, CheckCircle2 } from 'lucide-react';
import { communicationService } from '../services';
import { useSpeechRecognition } from '../hooks/useSpeechRecognition';
import { useToast } from '../context/ToastContext';
import { Badge, PageHeader, ScoreRing } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

export function CommunicationPage() {
  const [prompts, setPrompts] = useState([]);
  const [selectedPrompt, setSelectedPrompt] = useState('');
  const [evaluating, setEvaluating] = useState(false);
  const [result, setResult] = useState(null);
  const speech = useSpeechRecognition();
  const { showToast } = useToast();

  useEffect(() => {
    communicationService.getPrompts()
      .then((list) => {
        setPrompts(list);
        if (list[0]) setSelectedPrompt(list[0]);
      })
      .catch((err) => showToast(getErrorMessage(err), 'error'));
  }, []);

  const handleEvaluate = async () => {
    if (speech.transcript.trim().length < 10) {
      showToast('Record or type at least a short sentence before analyzing.', 'error');
      return;
    }
    speech.stop();
    setEvaluating(true);
    try {
      const data = await communicationService.evaluate({
        questionText: selectedPrompt,
        transcript: speech.transcript.trim(),
        durationSeconds: speech.elapsedSeconds || null,
      });
      setResult(data);
      showToast('Communication feedback ready!', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setEvaluating(false);
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Communication Skills Coach"
        subtitle="Practice spoken HR answers with browser speech-to-text, STAR structure analysis, filler-word tracking, and phrasing feedback."
        badge={<Badge variant={speech.isSupported ? 'emerald' : 'amber'}>{speech.isSupported ? 'Speech API Supported' : 'Typing Fallback Mode'}</Badge>}
      />

      <div className="rounded-xl bg-slate-100 dark:bg-navy-900 border border-slate-200 dark:border-slate-800 px-4 py-3 flex items-start gap-2.5 text-xs text-slate-600 dark:text-slate-300">
        <Info className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" />
        <span>
          Transparency notice: PrepAI evaluates answer text structure (STAR), relevance, grammar, vocabulary, speaking pace, and filler words only. It does <strong>not</strong> measure or infer emotions or personality traits from voice.
        </span>
      </div>

      <div className="grid lg:grid-cols-12 gap-6">
        <div className="lg:col-span-5 space-y-3">
          <h2 className="text-sm font-bold uppercase tracking-wider text-slate-500">Choose an HR Prompt</h2>
          {prompts.map((p) => (
            <button
              key={p}
              onClick={() => { setSelectedPrompt(p); setResult(null); }}
              className={`w-full text-left card p-4 text-sm font-medium transition-colors ${
                selectedPrompt === p
                  ? 'border-brand-cyan bg-cyan-50/40 dark:bg-cyan-950/20 text-navy-900 dark:text-white'
                  : 'text-slate-600 dark:text-slate-300 hover:border-slate-300'
              }`}
            >
              {p}
            </button>
          ))}
        </div>

        <div className="lg:col-span-7 space-y-5">
          <div className="card p-6 space-y-4">
            <p className="text-xs font-bold uppercase tracking-wider text-brand-purple dark:text-purple-400">Selected Question</p>
            <h3 className="text-lg font-extrabold text-navy-900 dark:text-white">{selectedPrompt}</h3>

            <div className="flex flex-wrap items-center gap-3 pt-1">
              {!speech.isListening ? (
                <button type="button" onClick={speech.start} className="btn-primary">
                  <Mic className="h-4 w-4" /> Start Recording
                </button>
              ) : (
                <button type="button" onClick={speech.stop} className="inline-flex items-center gap-2 rounded-xl bg-rose-600 hover:bg-rose-700 px-5 py-2.5 text-sm font-semibold text-white">
                  <MicOff className="h-4 w-4 animate-pulse" /> Stop ({speech.elapsedSeconds}s)
                </button>
              )}
              <button type="button" onClick={() => { speech.reset(); setResult(null); }} className="btn-secondary">
                <RotateCcw className="h-4 w-4" /> Reset
              </button>
              <span className="ml-auto text-xs font-mono text-slate-500">
                {speech.transcript.trim() ? speech.transcript.trim().split(/\s+/).length : 0} words
              </span>
            </div>

            {speech.error && <p className="text-xs text-amber-600 dark:text-amber-400">{speech.error}</p>}

            <div>
              <label className="label-text">Transcript (Editable)</label>
              <textarea
                rows={6}
                className="input-field"
                placeholder="Click 'Start Recording' to speak your answer, or type/edit your response directly here..."
                value={speech.transcript}
                onChange={(e) => speech.setTranscript(e.target.value)}
              />
            </div>

            <button type="button" disabled={evaluating} onClick={handleEvaluate} className="btn-accent w-full sm:w-auto">
              <Send className="h-4 w-4" /> {evaluating ? 'Analyzing Speech...' : 'Analyze Answer'}
            </button>
          </div>

          {result && (
            <div className="card p-6 space-y-5 border-l-4 border-l-brand-purple">
              <div className="flex flex-wrap items-center gap-6">
                <ScoreRing score={result.overallScore} max={10} label="Overall" />
                <div className="grid grid-cols-3 gap-3 flex-1 min-w-[220px]">
                  <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-3 text-center">
                    <p className="text-lg font-extrabold text-navy-900 dark:text-white">{result.structureScore}</p>
                    <p className="text-[11px] text-slate-500">Structure</p>
                  </div>
                  <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-3 text-center">
                    <p className="text-lg font-extrabold text-brand-cyan">{result.relevanceScore}</p>
                    <p className="text-[11px] text-slate-500">Relevance</p>
                  </div>
                  <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-3 text-center">
                    <p className="text-lg font-extrabold text-brand-purple dark:text-purple-400">{result.fluencyIndicator}</p>
                    <p className="text-[11px] text-slate-500">Fluency Ind.</p>
                  </div>
                </div>
              </div>

              <div className="flex flex-wrap gap-2 items-center text-xs">
                <span className="font-bold text-slate-500">STAR detected:</span>
                {['Situation', 'Task', 'Action', 'Result'].map((part) => {
                  const ok = result.starComponentsPresent?.includes(part);
                  return (
                    <Badge key={part} variant={ok ? 'emerald' : 'slate'}>
                      {ok && <CheckCircle2 className="h-3 w-3" />} {part}
                    </Badge>
                  );
                })}
                {result.wordsPerMinute && <Badge variant="cyan">{result.wordsPerMinute} WPM</Badge>}
                <Badge variant={result.fillerWordCount > 2 ? 'amber' : 'emerald'}>
                  {result.fillerWordCount} filler word(s)
                </Badge>
              </div>

              <div className="grid sm:grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1.5">Grammar & Clarity</p>
                  <ul className="space-y-1 text-slate-600 dark:text-slate-300 text-xs leading-relaxed">
                    {result.grammarSuggestions.map((g, i) => <li key={i}>• {g}</li>)}
                  </ul>
                </div>
                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1.5">Vocabulary Upgrades</p>
                  <ul className="space-y-1 text-slate-600 dark:text-slate-300 text-xs leading-relaxed">
                    {result.vocabularySuggestions.map((v, i) => <li key={i}>• {v}</li>)}
                  </ul>
                </div>
              </div>

              <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200 dark:border-slate-800">
                <p className="text-xs font-bold uppercase tracking-wider text-brand-purple dark:text-purple-400 mb-1">Suggested Improved Answer</p>
                <p className="text-sm text-slate-700 dark:text-slate-200 leading-relaxed">{result.improvedAnswer}</p>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
