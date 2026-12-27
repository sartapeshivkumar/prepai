import { useEffect, useState } from 'react';
import { BookOpen, ChevronDown, Copy, Sparkles } from 'lucide-react';
import { questionService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader, difficultyBadge } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const ROLES = ['Java Developer', 'React Developer', 'Python Developer', 'Full Stack Developer', 'Software Engineer'];
const DIFFICULTIES = ['Beginner', 'Intermediate', 'Advanced'];
const EXPERIENCE = ['Fresher', '1–2 years', '3–5 years'];

export function QuestionGeneratorPage() {
  const [technologies, setTechnologies] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [filterTech, setFilterTech] = useState('All');
  const [filterDiff, setFilterDiff] = useState('All');
  const [form, setForm] = useState({
    technology: 'Core Java',
    roleName: 'Java Developer',
    experienceLevel: 'Fresher',
    difficulty: 'Intermediate',
    count: 3,
  });
  const [expanded, setExpanded] = useState(null);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const { showToast } = useToast();

  useEffect(() => {
    Promise.all([questionService.getTechnologies(), questionService.listQuestions()])
      .then(([techs, qs]) => {
        setTechnologies(techs);
        setQuestions(qs);
        if (qs[0]) setExpanded(qs[0].id);
      })
      .catch((err) => showToast(getErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, []);

  const handleFilter = async (tech, diff) => {
    setFilterTech(tech);
    setFilterDiff(diff);
    try {
      const qs = await questionService.listQuestions({
        technology: tech !== 'All' ? tech : undefined,
        difficulty: diff !== 'All' ? diff : undefined,
      });
      setQuestions(qs);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    setGenerating(true);
    try {
      const created = await questionService.generateQuestions(form);
      setQuestions((prev) => [...created, ...prev]);
      if (created[0]) setExpanded(created[0].id);
      showToast(`Generated ${created.length} new ${form.technology} question(s)!`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setGenerating(false);
    }
  };

  const copyAnswer = (text) => {
    navigator.clipboard?.writeText(text);
    showToast('Sample answer copied!', 'info');
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="AI Question Generator"
        subtitle="Generate focused technical questions with explanations and sample answers across Java, Spring Boot, SQL, React, and DSA."
      />

      {/* Generator Bar */}
      <form onSubmit={handleGenerate} className="card p-5 grid sm:grid-cols-2 lg:grid-cols-6 gap-3 items-end">
        <div className="lg:col-span-2">
          <label className="label-text">Technology</label>
          <select className="input-field" value={form.technology} onChange={(e) => setForm({ ...form, technology: e.target.value })}>
            {technologies.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
        </div>
        <div>
          <label className="label-text">Job Role</label>
          <select className="input-field" value={form.roleName} onChange={(e) => setForm({ ...form, roleName: e.target.value })}>
            {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
          </select>
        </div>
        <div>
          <label className="label-text">Experience</label>
          <select className="input-field" value={form.experienceLevel} onChange={(e) => setForm({ ...form, experienceLevel: e.target.value })}>
            {EXPERIENCE.map((r) => <option key={r} value={r}>{r}</option>)}
          </select>
        </div>
        <div>
          <label className="label-text">Difficulty</label>
          <select className="input-field" value={form.difficulty} onChange={(e) => setForm({ ...form, difficulty: e.target.value })}>
            {DIFFICULTIES.map((d) => <option key={d} value={d}>{d}</option>)}
          </select>
        </div>
        <button type="submit" disabled={generating} className="btn-primary w-full h-[42px]">
          <Sparkles className="h-4 w-4" /> {generating ? 'Generating...' : 'Generate'}
        </button>
      </form>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-2">
        <select
          className="input-field !w-auto !py-1.5 text-xs font-semibold"
          value={filterTech}
          onChange={(e) => handleFilter(e.target.value, filterDiff)}
        >
          <option value="All">All Technologies</option>
          {technologies.map((t) => <option key={t} value={t}>{t}</option>)}
        </select>
        {['All', ...DIFFICULTIES].map((d) => (
          <button
            key={d}
            onClick={() => handleFilter(filterTech, d)}
            className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition-colors ${
              filterDiff === d
                ? 'bg-navy-900 text-white border-navy-900 dark:bg-brand-purple dark:border-brand-purple'
                : 'bg-white dark:bg-navy-900 text-slate-600 dark:text-slate-300'
            }`}
          >
            {d}
          </button>
        ))}
        <span className="ml-auto text-xs font-medium text-slate-500">{questions.length} questions</span>
      </div>

      {loading ? (
        <LoadingSpinner label="Loading question bank..." />
      ) : (
        <div className="space-y-3">
          {questions.map((q) => {
            const isOpen = expanded === q.id;
            return (
              <div key={q.id} className="card overflow-hidden">
                <button
                  onClick={() => setExpanded(isOpen ? null : q.id)}
                  className="w-full p-5 text-left flex items-start justify-between gap-4 hover:bg-slate-50/70 dark:hover:bg-navy-800/40 transition-colors"
                >
                  <div className="space-y-2 flex-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <Badge variant="purple">{q.technology}</Badge>
                      <Badge variant={difficultyBadge(q.difficulty)}>{q.difficulty}</Badge>
                      {q.roleName && <Badge variant="slate">{q.roleName}</Badge>}
                    </div>
                    <h3 className="text-sm sm:text-base font-bold text-navy-900 dark:text-white">{q.questionText}</h3>
                  </div>
                  <ChevronDown className={`h-5 w-5 text-slate-400 shrink-0 mt-1 transition-transform ${isOpen ? 'rotate-180' : ''}`} />
                </button>
                {isOpen && (
                  <div className="px-5 pb-5 pt-4 border-t border-slate-100 dark:border-slate-800 space-y-4">
                    <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200/70 dark:border-slate-800">
                      <div className="flex items-center justify-between mb-1.5">
                        <span className="text-xs font-bold uppercase tracking-wider text-brand-cyan flex items-center gap-1.5">
                          <BookOpen className="h-3.5 w-3.5" /> Sample Answer
                        </span>
                        <button
                          onClick={() => copyAnswer(q.sampleAnswer || '')}
                          className="text-xs font-semibold text-slate-500 hover:text-navy-900 dark:hover:text-white inline-flex items-center gap-1"
                        >
                          <Copy className="h-3.5 w-3.5" /> Copy
                        </button>
                      </div>
                      <p className="text-sm text-slate-700 dark:text-slate-200 leading-relaxed">{q.sampleAnswer}</p>
                    </div>
                    {q.explanation && (
                      <p className="text-xs text-slate-500 dark:text-slate-400">
                        <span className="font-bold text-slate-700 dark:text-slate-200">Why interviewers ask this:</span> {q.explanation}
                      </p>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
