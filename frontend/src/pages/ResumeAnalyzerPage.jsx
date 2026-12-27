import { useEffect, useState } from 'react';
import {
  FileText,
  Upload,
  CheckCircle2,
  AlertCircle,
  Sparkles,
  Trash2,
  GitCompare,
} from 'lucide-react';
import { resumeService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, PageHeader, ScoreRing } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const ROLES = ['Java Developer', 'React Developer', 'Python Developer', 'Full Stack Developer', 'Software Engineer'];

export function ResumeAnalyzerPage() {
  const [resumes, setResumes] = useState([]);
  const [selected, setSelected] = useState(null);
  const [file, setFile] = useState(null);
  const [resumeText, setResumeText] = useState('');
  const [targetRole, setTargetRole] = useState('Java Developer');
  const [jdText, setJdText] = useState('');
  const [analyzing, setAnalyzing] = useState(false);
  const [comparing, setComparing] = useState(false);
  const { showToast } = useToast();

  const loadResumes = async () => {
    try {
      const list = await resumeService.listResumes();
      setResumes(list);
      if (list.length > 0 && !selected) setSelected(list[0]);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  useEffect(() => {
    loadResumes();
  }, []);

  const handleAnalyze = async (e) => {
    e.preventDefault();
    if (!file && resumeText.trim().length < 20) {
      showToast('Upload a PDF/TXT resume or paste your resume text (min 20 characters).', 'error');
      return;
    }
    setAnalyzing(true);
    try {
      const result = await resumeService.analyze({ file, resumeText, targetRole });
      setResumes((prev) => [result, ...prev]);
      setSelected(result);
      setFile(null);
      setResumeText('');
      showToast('Resume analyzed successfully!', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleCompareJd = async (e) => {
    e.preventDefault();
    if (!selected) return;
    setComparing(true);
    try {
      const updated = await resumeService.compareJd(selected.id, jdText);
      setSelected(updated);
      setResumes((prev) => prev.map((r) => (r.id === updated.id ? updated : r)));
      showToast('Job description match computed!', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setComparing(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await resumeService.deleteResume(id);
      const next = resumes.filter((r) => r.id !== id);
      setResumes(next);
      if (selected?.id === id) setSelected(next[0] || null);
      showToast('Resume removed.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Resume Analyzer"
        subtitle="Upload your PDF resume to extract skills, uncover gaps, get role recommendations, and compare against any job description."
      />

      <div className="grid lg:grid-cols-12 gap-6">
        {/* Upload & History Column */}
        <div className="lg:col-span-5 space-y-5">
          <form onSubmit={handleAnalyze} className="card p-6 space-y-4">
            <h2 className="text-base font-bold text-navy-900 dark:text-white flex items-center gap-2">
              <Upload className="h-4 w-4 text-brand-cyan" /> Upload or Paste Resume
            </h2>

            <div>
              <label className="label-text">Target Job Role</label>
              <select className="input-field" value={targetRole} onChange={(e) => setTargetRole(e.target.value)}>
                {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
            </div>

            <label className="block cursor-pointer rounded-2xl border-2 border-dashed border-slate-300 dark:border-slate-700 hover:border-brand-cyan bg-slate-50 dark:bg-navy-950 p-6 text-center transition-colors">
              <input
                type="file"
                accept=".pdf,.txt,.md"
                className="hidden"
                onChange={(e) => setFile(e.target.files?.[0] || null)}
              />
              <FileText className="h-8 w-8 mx-auto text-brand-cyan mb-2" />
              <p className="text-sm font-semibold text-navy-900 dark:text-white">
                {file ? file.name : 'Click to upload PDF or TXT resume'}
              </p>
              <p className="text-xs text-slate-500 mt-1">Max 10 MB · Text-based PDFs recommended</p>
            </label>

            <div>
              <label className="label-text">Or Paste Resume Text (Fallback)</label>
              <textarea
                rows={4}
                className="input-field text-xs"
                placeholder="Paste your skills, projects, experience, and links here..."
                value={resumeText}
                onChange={(e) => setResumeText(e.target.value)}
              />
            </div>

            <button type="submit" disabled={analyzing} className="btn-primary w-full">
              <Sparkles className="h-4 w-4" /> {analyzing ? 'Analyzing Resume...' : 'Analyze Resume'}
            </button>
          </form>

          <div className="card p-5 space-y-3">
            <h3 className="text-sm font-bold text-navy-900 dark:text-white">Saved Resumes ({resumes.length})</h3>
            {resumes.length === 0 ? (
              <p className="text-xs text-slate-500 py-4 text-center">No resumes uploaded yet.</p>
            ) : (
              <div className="space-y-2">
                {resumes.map((r) => (
                  <div
                    key={r.id}
                    onClick={() => { setSelected(r); setJdText(r.jdText || ''); }}
                    className={`cursor-pointer flex items-center justify-between gap-2 p-3 rounded-xl border transition-colors ${
                      selected?.id === r.id
                        ? 'border-brand-cyan bg-cyan-50/50 dark:bg-cyan-950/20'
                        : 'border-slate-200 dark:border-slate-800 hover:bg-slate-50 dark:hover:bg-navy-800/50'
                    }`}
                  >
                    <div className="min-w-0">
                      <p className="text-sm font-semibold text-navy-900 dark:text-white truncate">{r.fileName}</p>
                      <p className="text-xs text-slate-500">Score: {r.compatibilityScore}% · {new Date(r.createdAt).toLocaleDateString()}</p>
                    </div>
                    <button
                      onClick={(e) => { e.stopPropagation(); handleDelete(r.id); }}
                      className="p-1.5 text-slate-400 hover:text-rose-500"
                      title="Delete resume"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Analysis Results Column */}
        <div className="lg:col-span-7 space-y-5">
          {!selected ? (
            <div className="card p-12 text-center space-y-2">
              <FileText className="h-10 w-10 text-slate-400 mx-auto" />
              <p className="font-bold text-navy-900 dark:text-white">No resume selected</p>
              <p className="text-sm text-slate-500">Upload a resume on the left to inspect skills, gaps, and JD match.</p>
            </div>
          ) : (
            <>
              <div className="card p-6 space-y-5">
                <div className="flex flex-col sm:flex-row sm:items-center gap-5">
                  <ScoreRing score={selected.compatibilityScore} max={100} size={96} label="Illustrative Score" />
                  <div className="flex-1 space-y-2">
                    <div className="flex items-center gap-2 flex-wrap">
                      <h2 className="text-lg font-extrabold text-navy-900 dark:text-white">{selected.fileName}</h2>
                      <Badge variant="cyan">Illustrative Compatibility Score</Badge>
                    </div>
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                      This score reflects keyword coverage, section presence, and measurable achievements—not an official ATS rating.
                    </p>
                    <div className="flex flex-wrap gap-1.5 pt-1">
                      <span className="text-xs font-semibold text-slate-500 mr-1">Recommended roles:</span>
                      {(selected.recommendedRoles || []).map((role) => (
                        <Badge key={role} variant="purple">{role}</Badge>
                      ))}
                    </div>
                  </div>
                </div>

                <div className="grid sm:grid-cols-2 gap-4">
                  <div className="rounded-xl bg-emerald-50/60 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-900 p-4">
                    <p className="text-xs font-bold uppercase tracking-wider text-emerald-700 dark:text-emerald-300 mb-2 flex items-center gap-1.5">
                      <CheckCircle2 className="h-3.5 w-3.5" /> Detected Skills ({selected.detectedSkills?.length || 0})
                    </p>
                    <div className="flex flex-wrap gap-1.5">
                      {(selected.detectedSkills || []).map((s) => (
                        <span key={s} className="text-xs font-medium px-2 py-0.5 rounded-md bg-white dark:bg-navy-900 text-emerald-800 dark:text-emerald-200 border border-emerald-200/70 dark:border-emerald-800">
                          {s}
                        </span>
                      ))}
                    </div>
                  </div>
                  <div className="rounded-xl bg-amber-50/60 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-900 p-4">
                    <p className="text-xs font-bold uppercase tracking-wider text-amber-800 dark:text-amber-300 mb-2 flex items-center gap-1.5">
                      <AlertCircle className="h-3.5 w-3.5" /> Missing Skills ({selected.missingSkills?.length || 0})
                    </p>
                    <div className="flex flex-wrap gap-1.5">
                      {(selected.missingSkills || []).length === 0 ? (
                        <span className="text-xs text-emerald-700">Great coverage for this target role!</span>
                      ) : (
                        selected.missingSkills.map((s) => (
                          <span key={s} className="text-xs font-medium px-2 py-0.5 rounded-md bg-white dark:bg-navy-900 text-amber-800 dark:text-amber-200 border border-amber-200/70 dark:border-amber-800">
                            {s}
                          </span>
                        ))
                      )}
                    </div>
                  </div>
                </div>

                <div className="grid sm:grid-cols-2 gap-4 text-sm">
                  <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200 dark:border-slate-800">
                    <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">Projects Review</p>
                    <p className="text-slate-600 dark:text-slate-300 text-xs leading-relaxed">{selected.projectsSummary}</p>
                  </div>
                  <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200 dark:border-slate-800">
                    <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-1">Experience Review</p>
                    <p className="text-slate-600 dark:text-slate-300 text-xs leading-relaxed">{selected.experienceSummary}</p>
                  </div>
                </div>

                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Improvement Suggestions</p>
                  <ul className="space-y-1.5 text-sm text-slate-700 dark:text-slate-300">
                    {(selected.improvementSuggestions || []).map((s, idx) => (
                      <li key={idx} className="flex items-start gap-2">
                        <span className="text-brand-cyan font-bold">→</span> <span>{s}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>

              {/* Job Description Comparison */}
              <form onSubmit={handleCompareJd} className="card p-6 space-y-4">
                <div className="flex items-center justify-between flex-wrap gap-2">
                  <h3 className="text-base font-bold text-navy-900 dark:text-white flex items-center gap-2">
                    <GitCompare className="h-4 w-4 text-brand-purple" /> Compare Against Job Description
                  </h3>
                  {selected.jdMatchScore != null && (
                    <Badge variant={selected.jdMatchScore >= 70 ? 'emerald' : 'amber'}>
                      JD Match: {selected.jdMatchScore}%
                    </Badge>
                  )}
                </div>
                <textarea
                  rows={4}
                  required
                  minLength={20}
                  className="input-field text-xs"
                  placeholder="Paste a target job description (requirements, technologies, responsibilities)..."
                  value={jdText}
                  onChange={(e) => setJdText(e.target.value)}
                />
                <div className="flex items-center justify-between gap-4 flex-wrap">
                  <button type="submit" disabled={comparing} className="btn-accent">
                    {comparing ? 'Comparing...' : 'Compare Keywords'}
                  </button>
                  {selected.jdMissingKeywords?.length > 0 && (
                    <div className="flex flex-wrap items-center gap-1.5">
                      <span className="text-xs font-semibold text-slate-500">Missing JD keywords:</span>
                      {selected.jdMissingKeywords.map((kw) => (
                        <Badge key={kw} variant="rose">{kw}</Badge>
                      ))}
                    </div>
                  )}
                </div>
              </form>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
