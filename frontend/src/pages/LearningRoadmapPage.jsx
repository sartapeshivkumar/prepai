import { useEffect, useState } from 'react';
import { CheckCircle2, Circle, Clock, Sparkles, Trash2 } from 'lucide-react';
import { roadmapService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const ROLES = ['Java Developer', 'React Developer', 'Python Developer', 'Full Stack Developer', 'Software Engineer'];
const DURATIONS = [7, 14, 21, 30];

export function LearningRoadmapPage() {
  const [roadmaps, setRoadmaps] = useState([]);
  const [active, setActive] = useState(null);
  const [targetRole, setTargetRole] = useState('Java Developer');
  const [durationDays, setDurationDays] = useState(7);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const { showToast } = useToast();

  const loadRoadmaps = async () => {
    try {
      const list = await roadmapService.listRoadmaps();
      setRoadmaps(list);
      setActive(list.find((r) => r.active) || list[0] || null);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRoadmaps();
  }, []);

  const handleGenerate = async (e) => {
    e.preventDefault();
    setGenerating(true);
    try {
      const created = await roadmapService.generateRoadmap({ targetRole, durationDays });
      setRoadmaps((prev) => [created, ...prev.map((r) => ({ ...r, active: false }))]);
      setActive(created);
      showToast(`Generated ${created.title}!`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setGenerating(false);
    }
  };

  const setStatus = async (item, status) => {
    try {
      await roadmapService.updateTopic(item.id, { status, notes: item.notes || '' });
      const list = await roadmapService.listRoadmaps();
      setRoadmaps(list);
      const refreshed = list.find((r) => r.id === active.id);
      if (refreshed) setActive(refreshed);
      showToast(`Day ${item.dayNumber} marked ${status.replace('_', ' ')}`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const handleDelete = async (id) => {
    try {
      await roadmapService.deleteRoadmap(id);
      const remaining = roadmaps.filter((r) => r.id !== id);
      setRoadmaps(remaining);
      setActive(remaining[0] || null);
      showToast('Roadmap deleted.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading learning roadmap..." />;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Personalized Learning Roadmap"
        subtitle="Generate day-by-day preparation plans tailored to your target role and resume skill gaps."
      />

      {/* Generator Card */}
      <form onSubmit={handleGenerate} className="card p-5 flex flex-col sm:flex-row sm:items-end gap-4">
        <div className="flex-1">
          <label className="label-text">Target Job Role</label>
          <select className="input-field" value={targetRole} onChange={(e) => setTargetRole(e.target.value)}>
            {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
          </select>
        </div>
        <div className="w-full sm:w-44">
          <label className="label-text">Plan Duration</label>
          <select className="input-field" value={durationDays} onChange={(e) => setDurationDays(Number(e.target.value))}>
            {DURATIONS.map((d) => <option key={d} value={d}>{d} Days</option>)}
          </select>
        </div>
        <button type="submit" disabled={generating} className="btn-primary h-[42px] shrink-0">
          <Sparkles className="h-4 w-4" /> {generating ? 'Generating...' : 'Generate New Plan'}
        </button>
      </form>

      {!active ? (
        <div className="card p-10 text-center text-sm text-slate-500">
          No learning plan yet. Pick your target role above and generate one!
        </div>
      ) : (
        <div className="space-y-5">
          {/* Active Plan Header */}
          <div className="card p-6 space-y-4">
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <div className="flex items-center gap-2 flex-wrap">
                  <h2 className="text-xl font-extrabold text-navy-900 dark:text-white">{active.title}</h2>
                  <Badge variant="purple">{active.targetRole}</Badge>
                </div>
                <div className="flex flex-wrap gap-1.5 mt-2">
                  <span className="text-xs font-semibold text-slate-500">Focus areas:</span>
                  {(active.focusAreas || []).map((f) => <Badge key={f} variant="cyan">{f}</Badge>)}
                </div>
              </div>
              <div className="flex items-center gap-3">
                <div className="text-right">
                  <p className="text-2xl font-extrabold text-brand-cyan">{active.completionPercent}%</p>
                  <p className="text-xs text-slate-500">{active.completedCount}/{active.totalCount} completed</p>
                </div>
                <button
                  onClick={() => handleDelete(active.id)}
                  className="p-2 rounded-xl border border-slate-200 dark:border-slate-700 text-slate-400 hover:text-rose-500"
                  title="Delete roadmap"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            </div>
            <div className="h-2.5 rounded-full bg-slate-100 dark:bg-navy-800 overflow-hidden">
              <div className="h-full bg-brand-cyan transition-all duration-500" style={{ width: `${active.completionPercent}%` }} />
            </div>
          </div>

          {/* Day-by-Day Timeline */}
          <div className="space-y-3">
            {active.items.map((item) => {
              const done = item.status === 'COMPLETED';
              const inProg = item.status === 'IN_PROGRESS';
              return (
                <div key={item.id} className={`card p-5 flex flex-col sm:flex-row sm:items-start gap-4 ${done ? 'opacity-85' : ''}`}>
                  <button
                    onClick={() => setStatus(item, done ? 'PENDING' : 'COMPLETED')}
                    className="shrink-0 mt-0.5"
                    title="Toggle completed"
                  >
                    {done ? (
                      <CheckCircle2 className="h-6 w-6 text-emerald-500" />
                    ) : (
                      <Circle className={`h-6 w-6 ${inProg ? 'text-brand-cyan' : 'text-slate-300 dark:text-slate-600'}`} />
                    )}
                  </button>
                  <div className="flex-1 space-y-1.5">
                    <div className="flex flex-wrap items-center gap-2">
                      <Badge variant="navy">Day {item.dayNumber}</Badge>
                      <Badge variant="purple">{item.category}</Badge>
                      <span className="text-xs text-slate-400 inline-flex items-center gap-1">
                        <Clock className="h-3 w-3" /> {item.estimatedMinutes} min
                      </span>
                    </div>
                    <h3 className={`text-base font-bold ${done ? 'line-through text-slate-400' : 'text-navy-900 dark:text-white'}`}>
                      {item.topicTitle}
                    </h3>
                    <p className="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">{item.description}</p>
                    {item.resources && (
                      <p className="text-xs text-slate-500">
                        <strong className="text-slate-700 dark:text-slate-300">Resources:</strong> {item.resources}
                      </p>
                    )}
                  </div>
                  <div className="shrink-0">
                    <select
                      className="input-field !py-1.5 !text-xs font-semibold"
                      value={item.status}
                      onChange={(e) => setStatus(item, e.target.value)}
                    >
                      <option value="PENDING">Pending</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="COMPLETED">Completed</option>
                    </select>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}
