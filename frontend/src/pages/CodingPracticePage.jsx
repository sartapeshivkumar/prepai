import { useEffect, useState } from 'react';
import { CheckCircle2, Code2, Play, RotateCcw, Send, ShieldAlert, XCircle } from 'lucide-react';
import { codingService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader, difficultyBadge } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const DIFFICULTIES = ['All', 'Easy', 'Medium', 'Hard'];
const CATEGORIES = ['All', 'Arrays', 'Strings', 'Linked Lists', 'Sorting', 'Searching', 'Recursion', 'Dynamic Programming'];

export function CodingPracticePage() {
  const [problems, setProblems] = useState([]);
  const [selected, setSelected] = useState(null);
  const [filterDiff, setFilterDiff] = useState('All');
  const [filterCat, setFilterCat] = useState('All');
  const [code, setCode] = useState('');
  const [customInput, setCustomInput] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);
  const { showToast } = useToast();

  const loadProblems = async (diff = filterDiff, cat = filterCat) => {
    try {
      const list = await codingService.listProblems({
        difficulty: diff !== 'All' ? diff : undefined,
        category: cat !== 'All' ? cat : undefined,
      });
      setProblems(list);
      if (list.length > 0 && (!selected || !list.some((p) => p.id === selected.id))) {
        setSelected(list[0]);
        setCode(list[0].starterCode);
        setResult(null);
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProblems();
  }, []);

  const chooseProblem = (p) => {
    setSelected(p);
    setCode(p.starterCode);
    setResult(null);
    setCustomInput('');
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Tab') {
      e.preventDefault();
      const start = e.target.selectionStart;
      const end = e.target.selectionEnd;
      const next = code.substring(0, start) + '    ' + code.substring(end);
      setCode(next);
      setTimeout(() => {
        e.target.selectionStart = e.target.selectionEnd = start + 4;
      }, 0);
    }
  };

  const runAction = async (mode) => {
    if (!selected) return;
    setRunning(true);
    try {
      const res = mode === 'submit'
        ? await codingService.submitCode(selected.id, { language: 'JAVA', sourceCode: code, customInput })
        : await codingService.runCode(selected.id, { language: 'JAVA', sourceCode: code, customInput });
      setResult(res);
      if (mode === 'submit') {
        showToast(res.status === 'ACCEPTED' ? 'Accepted! All simulated test cases passed.' : `Status: ${res.status}`, res.status === 'ACCEPTED' ? 'success' : 'info');
        loadProblems();
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setRunning(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading coding problems..." />;

  return (
    <div className="space-y-5">
      <PageHeader
        title="Coding Practice"
        subtitle="Sharpen DSA skills in Java with structured test cases, hints, and submission history."
        badge={
          <Badge variant="amber">
            <ShieldAlert className="h-3.5 w-3.5" /> Safe MOCK_SANDBOX Mode
          </Badge>
        }
      />

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-2">
        {DIFFICULTIES.map((d) => (
          <button
            key={d}
            onClick={() => { setFilterDiff(d); loadProblems(d, filterCat); }}
            className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition-colors ${
              filterDiff === d
                ? 'bg-navy-900 text-white border-navy-900 dark:bg-brand-purple dark:border-brand-purple'
                : 'bg-white dark:bg-navy-900 text-slate-600 dark:text-slate-300'
            }`}
          >
            {d}
          </button>
        ))}
        <select
          className="input-field !w-auto !py-1.5 text-xs font-semibold"
          value={filterCat}
          onChange={(e) => { setFilterCat(e.target.value); loadProblems(filterDiff, e.target.value); }}
        >
          {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
        </select>
      </div>

      <div className="grid lg:grid-cols-12 gap-5 items-start">
        {/* Problem List */}
        <div className="lg:col-span-3 space-y-2 max-h-[680px] overflow-y-auto pr-1">
          {problems.map((p) => (
            <button
              key={p.id}
              onClick={() => chooseProblem(p)}
              className={`w-full text-left card p-3.5 transition-all ${
                selected?.id === p.id
                  ? 'border-brand-cyan ring-1 ring-brand-cyan/40'
                  : 'hover:border-slate-300 dark:hover:border-slate-700'
              }`}
            >
              <div className="flex items-center justify-between gap-2">
                <p className="text-sm font-bold text-navy-900 dark:text-white truncate">{p.title}</p>
                {p.solved && <CheckCircle2 className="h-4 w-4 text-emerald-500 shrink-0" />}
              </div>
              <div className="flex items-center gap-1.5 mt-2">
                <Badge variant={difficultyBadge(p.difficulty)}>{p.difficulty}</Badge>
                <span className="text-[11px] text-slate-500 truncate">{p.category}</span>
              </div>
            </button>
          ))}
        </div>

        {/* Workspace */}
        {selected && (
          <div className="lg:col-span-9 space-y-5">
            {/* Problem Statement */}
            <div className="card p-5 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2.5 flex-wrap">
                  <h2 className="text-xl font-extrabold text-navy-900 dark:text-white">{selected.title}</h2>
                  <Badge variant={difficultyBadge(selected.difficulty)}>{selected.difficulty}</Badge>
                  <Badge variant="purple">{selected.category}</Badge>
                  {selected.solved && <Badge variant="emerald">Solved</Badge>}
                </div>
                <span className="text-xs font-semibold text-slate-400">{selected.testCaseCount} test cases</span>
              </div>
              <p className="text-sm text-slate-700 dark:text-slate-200 leading-relaxed whitespace-pre-line">{selected.description}</p>
              {selected.examples?.length > 0 && (
                <div className="grid sm:grid-cols-2 gap-3">
                  {selected.examples.map((ex, i) => (
                    <div key={i} className="rounded-xl bg-slate-50 dark:bg-navy-950 border border-slate-200/70 dark:border-slate-800 p-3 text-xs font-mono space-y-1">
                      <p className="font-sans font-bold text-slate-500 uppercase tracking-wider text-[10px]">Example {i + 1}</p>
                      <p><span className="text-slate-400">Input:</span> {ex.input}</p>
                      <p><span className="text-slate-400">Output:</span> {ex.output}</p>
                      {ex.explanation && <p className="font-sans text-slate-500 pt-0.5">{ex.explanation}</p>}
                    </div>
                  ))}
                </div>
              )}
              <div className="flex flex-col sm:flex-row gap-3 text-xs text-slate-500 dark:text-slate-400 pt-1">
                {selected.constraintsText && (
                  <p><strong className="text-slate-700 dark:text-slate-200">Constraints:</strong> {selected.constraintsText}</p>
                )}
                {selected.solutionHints && (
                  <p><strong className="text-brand-cyan">Hint:</strong> {selected.solutionHints}</p>
                )}
              </div>
            </div>

            {/* Editor */}
            <div className="card overflow-hidden">
              <div className="bg-navy-900 px-4 py-2.5 flex items-center justify-between text-white">
                <span className="text-xs font-semibold inline-flex items-center gap-2">
                  <Code2 className="h-4 w-4 text-brand-cyan" /> Solution.java (Java 17)
                </span>
                <button
                  type="button"
                  onClick={() => setCode(selected.starterCode)}
                  className="text-xs text-slate-300 hover:text-white inline-flex items-center gap-1"
                >
                  <RotateCcw className="h-3.5 w-3.5" /> Reset Starter
                </button>
              </div>
              <textarea
                rows={13}
                spellCheck={false}
                onKeyDown={handleKeyDown}
                value={code}
                onChange={(e) => setCode(e.target.value)}
                className="w-full bg-[#0B1120] text-slate-100 font-mono text-sm p-4 leading-relaxed focus:outline-none resize-y"
              />
              <div className="p-4 border-t border-slate-200 dark:border-slate-800 space-y-3 bg-white dark:bg-navy-900">
                <div className="grid sm:grid-cols-12 gap-3 items-end">
                  <div className="sm:col-span-7">
                    <label className="label-text">Custom Input (Optional)</label>
                    <input
                      className="input-field font-mono text-xs"
                      placeholder="e.g., [2,7,11,15], 9"
                      value={customInput}
                      onChange={(e) => setCustomInput(e.target.value)}
                    />
                  </div>
                  <div className="sm:col-span-5 flex gap-2 justify-end">
                    <button type="button" disabled={running} onClick={() => runAction('run')} className="btn-secondary flex-1">
                      <Play className="h-4 w-4" /> Run Code
                    </button>
                    <button type="button" disabled={running} onClick={() => runAction('submit')} className="btn-accent flex-1">
                      <Send className="h-4 w-4" /> Submit
                    </button>
                  </div>
                </div>
                <p className="text-[11px] text-slate-500">
                  Security note: Submitted code is evaluated using a static structural simulation (<code className="font-mono">MOCK_SANDBOX</code>). Arbitrary Java code is never executed on the Spring Boot server.
                </p>
              </div>
            </div>

            {/* Execution Output */}
            {result && (
              <div className={`card p-5 space-y-4 border-l-4 ${result.status === 'ACCEPTED' ? 'border-l-emerald-500' : 'border-l-amber-500'}`}>
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    {result.status === 'ACCEPTED' ? (
                      <CheckCircle2 className="h-5 w-5 text-emerald-500" />
                    ) : (
                      <XCircle className="h-5 w-5 text-amber-500" />
                    )}
                    <span className="font-extrabold text-navy-900 dark:text-white">{result.status}</span>
                    <Badge variant="slate">{result.passedTestCases}/{result.totalTestCases} Passed</Badge>
                  </div>
                  <span className="text-xs font-mono text-slate-500">
                    {result.runtimeMs} ms · {result.memoryKb ? Math.round(result.memoryKb / 1024) : 0} MB · {result.executionMode}
                  </span>
                </div>
                <pre className="rounded-xl bg-slate-950 text-slate-100 p-3.5 text-xs font-mono whitespace-pre-wrap overflow-x-auto">
                  {result.executionOutput}
                </pre>
                {result.testResults?.length > 0 && (
                  <div className="grid sm:grid-cols-2 gap-2.5">
                    {result.testResults.map((tc) => (
                      <div key={tc.index} className={`rounded-xl border p-3 text-xs font-mono ${tc.passed ? 'bg-emerald-50/60 dark:bg-emerald-950/30 border-emerald-200 dark:border-emerald-900' : 'bg-rose-50/60 dark:bg-rose-950/30 border-rose-200 dark:border-rose-900'}`}>
                        <p className="font-sans font-bold mb-1">Test Case #{tc.index} — {tc.passed ? 'PASS' : 'FAIL'}</p>
                        <p className="truncate"><span className="opacity-60">In:</span> {tc.inputPreview}</p>
                        <p className="truncate"><span className="opacity-60">Expected:</span> {tc.expectedOutput}</p>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
