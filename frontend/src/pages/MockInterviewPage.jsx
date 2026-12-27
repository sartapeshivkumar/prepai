import { useEffect, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Clock,
  History,
  Play,
  Send,
  Sparkles,
  Trash2,
  AlertTriangle,
} from 'lucide-react';
import { interviewService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader, ScoreRing, difficultyBadge } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const ROLES = ['Java Developer', 'React Developer', 'Python Developer', 'Full Stack Developer', 'Software Engineer'];
const EXPERIENCE = ['Fresher', '1–2 years', '3–5 years'];
const DIFFICULTIES = ['Beginner', 'Intermediate', 'Advanced'];
const TYPES = ['Technical', 'HR', 'Coding', 'Behavioral'];

export function MockInterviewPage() {
  const [tab, setTab] = useState('configure'); // configure | active | history
  const [config, setConfig] = useState({
    roleName: 'Java Developer',
    experienceLevel: 'Fresher',
    difficulty: 'Intermediate',
    interviewType: 'Technical',
    questionCount: 4,
  });
  const [sessions, setSessions] = useState([]);
  const [activeSession, setActiveSession] = useState(null);
  const [currentIdx, setCurrentIdx] = useState(0);
  const [answerText, setAnswerText] = useState('');
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const { showToast } = useToast();

  const loadHistory = async () => {
    try {
      const list = await interviewService.listSessions();
      setSessions(list);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const handleStart = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const session = await interviewService.createSession(config);
      setActiveSession(session);
      setCurrentIdx(0);
      setAnswerText('');
      setTab('active');
      loadHistory();
      showToast('Mock interview generated! Take your time answering each question.', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  const openSession = async (id) => {
    setLoading(true);
    try {
      const session = await interviewService.getSession(id);
      setActiveSession(session);
      const firstUnanswered = session.questions.findIndex((q) => !q.evaluation);
      const idx = firstUnanswered >= 0 ? firstUnanswered : 0;
      setCurrentIdx(idx);
      setAnswerText(session.questions[idx]?.evaluation?.answerText || '');
      setTab('active');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await interviewService.deleteSession(id);
      setSessions((prev) => prev.filter((s) => s.id !== id));
      if (activeSession?.id === id) {
        setActiveSession(null);
        setTab('configure');
      }
      showToast('Interview session deleted.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const handleSubmitAnswer = async () => {
    const q = activeSession?.questions?.[currentIdx];
    if (!q || answerText.trim().length < 5) {
      showToast('Please write a complete answer (at least 5 characters).', 'error');
      return;
    }
    setSubmitting(true);
    try {
      await interviewService.submitAnswer(activeSession.id, q.id, {
        answerText: answerText.trim(),
        inputMode: 'TEXT',
      });
      const updated = await interviewService.getSession(activeSession.id);
      setActiveSession(updated);
      loadHistory();
      showToast('Answer evaluated by AI!', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const goToQuestion = (idx) => {
    setCurrentIdx(idx);
    setAnswerText(activeSession.questions[idx]?.evaluation?.answerText || '');
  };

  const currentQuestion = activeSession?.questions?.[currentIdx];
  const progressPct = activeSession?.totalQuestions
    ? Math.round((activeSession.answeredQuestions / activeSession.totalQuestions) * 100)
    : 0;

  return (
    <div className="space-y-6">
      <PageHeader
        title="AI Mock Interview"
        subtitle="Configure role-specific rounds, answer one question at a time, and receive detailed AI rubric feedback."
        badge={<Badge variant="cyan">{activeSession?.aiMode === 'LIVE' ? 'Live LLM Mode' : 'AI Mock Evaluator'}</Badge>}
        action={
          <div className="inline-flex rounded-xl bg-white dark:bg-navy-900 border border-slate-200 dark:border-slate-700 p-1">
            <button
              onClick={() => setTab('configure')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${tab === 'configure' ? 'bg-navy-900 text-white dark:bg-brand-purple' : 'text-slate-600 dark:text-slate-300'}`}
            >
              Configure
            </button>
            {activeSession && (
              <button
                onClick={() => setTab('active')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${tab === 'active' ? 'bg-navy-900 text-white dark:bg-brand-purple' : 'text-slate-600 dark:text-slate-300'}`}
              >
                Active Round
              </button>
            )}
            <button
              onClick={() => setTab('history')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors inline-flex items-center gap-1 ${tab === 'history' ? 'bg-navy-900 text-white dark:bg-brand-purple' : 'text-slate-600 dark:text-slate-300'}`}
            >
              <History className="h-3.5 w-3.5" /> History ({sessions.length})
            </button>
          </div>
        }
      />

      {loading && <LoadingSpinner label="Preparing interview session..." />}

      {!loading && tab === 'configure' && (
        <div className="grid lg:grid-cols-3 gap-6">
          <form onSubmit={handleStart} className="card p-6 lg:col-span-2 space-y-5">
            <h2 className="text-lg font-bold text-navy-900 dark:text-white flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-brand-purple" /> Interview Configuration
            </h2>
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="label-text">Job Role</label>
                <select className="input-field" value={config.roleName} onChange={(e) => setConfig({ ...config, roleName: e.target.value })}>
                  {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
                </select>
              </div>
              <div>
                <label className="label-text">Experience Level</label>
                <select className="input-field" value={config.experienceLevel} onChange={(e) => setConfig({ ...config, experienceLevel: e.target.value })}>
                  {EXPERIENCE.map((r) => <option key={r} value={r}>{r}</option>)}
                </select>
              </div>
              <div>
                <label className="label-text">Difficulty</label>
                <select className="input-field" value={config.difficulty} onChange={(e) => setConfig({ ...config, difficulty: e.target.value })}>
                  {DIFFICULTIES.map((r) => <option key={r} value={r}>{r}</option>)}
                </select>
              </div>
              <div>
                <label className="label-text">Interview Type</label>
                <select className="input-field" value={config.interviewType} onChange={(e) => setConfig({ ...config, interviewType: e.target.value })}>
                  {TYPES.map((r) => <option key={r} value={r}>{r}</option>)}
                </select>
              </div>
            </div>
            <div>
              <div className="flex justify-between items-center mb-1.5">
                <label className="label-text !mb-0">Number of Questions</label>
                <span className="text-sm font-bold text-brand-cyan">{config.questionCount} questions</span>
              </div>
              <input
                type="range"
                min={2}
                max={8}
                value={config.questionCount}
                onChange={(e) => setConfig({ ...config, questionCount: Number(e.target.value) })}
                className="w-full accent-brand-cyan"
              />
            </div>
            <button type="submit" className="btn-primary !px-6">
              <Play className="h-4 w-4" /> Start AI Mock Interview
            </button>
          </form>

          <div className="card p-6 space-y-4">
            <h3 className="text-base font-bold text-navy-900 dark:text-white">How scoring works</h3>
            <ul className="space-y-3 text-sm text-slate-600 dark:text-slate-300">
              <li className="flex gap-2.5"><CheckCircle2 className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" /> Concept accuracy & technical depth</li>
              <li className="flex gap-2.5"><CheckCircle2 className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" /> Logical structure & real-world examples</li>
              <li className="flex gap-2.5"><CheckCircle2 className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" /> Clarity, grammar & communication flow</li>
              <li className="flex gap-2.5"><CheckCircle2 className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" /> Actionable ideal answer comparison</li>
            </ul>
          </div>
        </div>
      )}

      {!loading && tab === 'active' && activeSession && currentQuestion && (
        <div className="space-y-5">
          {/* Progress header */}
          <div className="card p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
            <div>
              <p className="text-sm font-bold text-navy-900 dark:text-white">
                {activeSession.roleName} · {activeSession.interviewType}
              </p>
              <p className="text-xs text-slate-500">
                {activeSession.difficulty} · {activeSession.experienceLevel} · {activeSession.answeredQuestions}/{activeSession.totalQuestions} answered
              </p>
            </div>
            <div className="flex items-center gap-3 w-full sm:w-64">
              <div className="flex-1 h-2 rounded-full bg-slate-200 dark:bg-navy-800 overflow-hidden">
                <div className="h-full bg-brand-cyan transition-all" style={{ width: `${progressPct}%` }} />
              </div>
              <span className="text-xs font-bold text-navy-900 dark:text-white">{progressPct}%</span>
            </div>
          </div>

          {/* Question Pills */}
          <div className="flex flex-wrap gap-2">
            {activeSession.questions.map((q, idx) => (
              <button
                key={q.id}
                onClick={() => goToQuestion(idx)}
                className={`h-9 px-3.5 rounded-xl text-xs font-bold border transition-colors ${
                  idx === currentIdx
                    ? 'bg-navy-900 text-white border-navy-900 dark:bg-brand-purple dark:border-brand-purple'
                    : q.evaluation
                    ? 'bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/50 dark:text-emerald-300 dark:border-emerald-800'
                    : 'bg-white dark:bg-navy-900 text-slate-600 dark:text-slate-300'
                }`}
              >
                Q{idx + 1} {q.evaluation ? `(${q.evaluation.score})` : ''}
              </button>
            ))}
          </div>

          {/* Active Question Card */}
          <div className="card p-6 space-y-5">
            <div className="flex items-center justify-between gap-2 flex-wrap">
              <div className="flex items-center gap-2">
                <Badge variant="purple">{currentQuestion.technology}</Badge>
                <Badge variant={difficultyBadge(currentQuestion.difficulty)}>{currentQuestion.difficulty}</Badge>
              </div>
              <span className="text-xs font-semibold text-slate-400">
                Question {currentIdx + 1} of {activeSession.totalQuestions}
              </span>
            </div>

            <h2 className="text-xl font-bold text-navy-900 dark:text-white leading-snug">
              {currentQuestion.questionText}
            </h2>

            <div>
              <label className="label-text">Your Answer</label>
              <textarea
                rows={6}
                className="input-field resize-y"
                placeholder="Write a clear, structured answer explaining concepts, trade-offs, and an example..."
                value={answerText}
                onChange={(e) => setAnswerText(e.target.value)}
              />
            </div>

            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex gap-2">
                <button
                  type="button"
                  disabled={currentIdx === 0}
                  onClick={() => goToQuestion(currentIdx - 1)}
                  className="btn-secondary !py-2"
                >
                  <ArrowLeft className="h-4 w-4" /> Previous
                </button>
                <button
                  type="button"
                  disabled={currentIdx >= activeSession.questions.length - 1}
                  onClick={() => goToQuestion(currentIdx + 1)}
                  className="btn-secondary !py-2"
                >
                  Next <ArrowRight className="h-4 w-4" />
                </button>
              </div>
              <button
                type="button"
                disabled={submitting}
                onClick={handleSubmitAnswer}
                className="btn-accent"
              >
                <Send className="h-4 w-4" /> {submitting ? 'Evaluating...' : currentQuestion.evaluation ? 'Re-evaluate Answer' : 'Submit Answer'}
              </button>
            </div>
          </div>

          {/* Evaluation Card */}
          {currentQuestion.evaluation && (
            <div className="card p-6 space-y-5 border-l-4 border-l-brand-cyan">
              <div className="flex flex-col sm:flex-row sm:items-center gap-5">
                <ScoreRing score={currentQuestion.evaluation.score} max={10} label="Overall Score" />
                <div className="grid sm:grid-cols-2 gap-4 flex-1">
                  <div className="rounded-xl bg-emerald-50/70 dark:bg-emerald-950/30 border border-emerald-200/70 dark:border-emerald-900 p-4">
                    <p className="text-xs font-bold uppercase tracking-wider text-emerald-700 dark:text-emerald-300 mb-2">Strengths</p>
                    <ul className="space-y-1.5 text-sm text-emerald-900 dark:text-emerald-100">
                      {currentQuestion.evaluation.strengths.map((s, i) => <li key={i}>• {s}</li>)}
                    </ul>
                  </div>
                  <div className="rounded-xl bg-amber-50/70 dark:bg-amber-950/30 border border-amber-200/70 dark:border-amber-900 p-4">
                    <p className="text-xs font-bold uppercase tracking-wider text-amber-800 dark:text-amber-300 mb-2 flex items-center gap-1">
                      <AlertTriangle className="h-3.5 w-3.5" /> Weaknesses
                    </p>
                    <ul className="space-y-1.5 text-sm text-amber-900 dark:text-amber-100">
                      {currentQuestion.evaluation.weaknesses.map((w, i) => <li key={i}>• {w}</li>)}
                    </ul>
                  </div>
                </div>
              </div>

              <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200 dark:border-slate-800">
                <p className="text-xs font-bold uppercase tracking-wider text-brand-purple dark:text-purple-400 mb-1.5">Ideal Answer</p>
                <p className="text-sm text-slate-700 dark:text-slate-200 leading-relaxed">{currentQuestion.evaluation.idealAnswer}</p>
              </div>

              <div className="grid sm:grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">Improvement Suggestions</p>
                  <ul className="space-y-1 text-slate-600 dark:text-slate-300">
                    {currentQuestion.evaluation.improvementSuggestions.map((item, i) => <li key={i}>→ {item}</li>)}
                  </ul>
                </div>
                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">Grammar & Clarity</p>
                  <p className="text-slate-600 dark:text-slate-300">{currentQuestion.evaluation.grammarFeedback}</p>
                </div>
              </div>
            </div>
          )}

          {/* Session Summary Banner when Completed */}
          {activeSession.status === 'COMPLETED' && (
            <div className="card p-6 bg-navy-900 text-white flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div>
                <Badge variant="emerald">Interview Completed</Badge>
                <h3 className="text-xl font-extrabold mt-2">
                  Final Score: {activeSession.averageScore?.toFixed(1)} / 10
                </h3>
                <p className="text-sm text-slate-300 mt-1">{activeSession.summaryFeedback}</p>
              </div>
              <button onClick={() => setTab('configure')} className="btn-accent shrink-0">
                Start Another Interview
              </button>
            </div>
          )}
        </div>
      )}

      {!loading && tab === 'history' && (
        <div className="space-y-3">
          {sessions.length === 0 ? (
            <div className="card p-10 text-center text-sm text-slate-500">
              No saved mock interviews yet. Configure your first session to get started.
            </div>
          ) : (
            sessions.map((s) => (
              <div key={s.id} className="card p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center gap-2 flex-wrap">
                    <h3 className="text-base font-bold text-navy-900 dark:text-white">{s.roleName}</h3>
                    <Badge variant="purple">{s.interviewType}</Badge>
                    <Badge variant={difficultyBadge(s.difficulty)}>{s.difficulty}</Badge>
                    <Badge variant={s.status === 'COMPLETED' ? 'emerald' : 'cyan'}>{s.status}</Badge>
                  </div>
                  <p className="text-xs text-slate-500 flex items-center gap-3">
                    <span>{s.experienceLevel}</span>
                    <span>{s.answeredQuestions}/{s.totalQuestions} questions answered</span>
                    <span className="inline-flex items-center gap-1"><Clock className="h-3 w-3" /> {new Date(s.createdAt).toLocaleDateString()}</span>
                  </p>
                </div>
                <div className="flex items-center gap-3">
                  {s.averageScore != null && (
                    <span className="text-lg font-extrabold text-brand-cyan">{s.averageScore.toFixed(1)}/10</span>
                  )}
                  <button onClick={() => openSession(s.id)} className="btn-secondary !py-2 !text-xs">
                    {s.status === 'COMPLETED' ? 'Review' : 'Resume'}
                  </button>
                  <button
                    onClick={() => handleDelete(s.id)}
                    className="p-2 rounded-xl border border-slate-200 dark:border-slate-700 text-slate-400 hover:text-rose-500 hover:border-rose-300 transition-colors"
                    title="Delete session"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
