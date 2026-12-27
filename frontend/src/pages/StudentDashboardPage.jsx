import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import {
  ArrowRight,
  CheckCircle2,
  Circle,
  Code2,
  FileText,
  MessageSquareCode,
  Sparkles,
  Target,
  TrendingUp,
} from 'lucide-react';
import { analyticsService, interviewService, roadmapService } from '../services';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, difficultyBadge } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

export function StudentDashboardPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const [analytics, setAnalytics] = useState(null);
  const [sessions, setSessions] = useState([]);
  const [roadmap, setRoadmap] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    try {
      const [a, s, r] = await Promise.all([
        analyticsService.getAnalytics(),
        interviewService.listSessions(),
        roadmapService.listRoadmaps(),
      ]);
      setAnalytics(a);
      setSessions(s.slice(0, 5));
      setRoadmap(r.find((item) => item.active) || r[0] || null);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const toggleGoal = async (topic) => {
    const next = topic.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED';
    try {
      await roadmapService.updateTopic(topic.id, { status: next, notes: topic.notes || '' });
      showToast(next === 'COMPLETED' ? `Completed: ${topic.topicTitle}` : `Reopened: ${topic.topicTitle}`, 'success');
      loadData();
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading your preparation dashboard..." />;

  const kpis = [
    {
      label: 'Interviews Completed',
      value: analytics?.totalInterviewsCompleted ?? 0,
      sub: 'Saved mock sessions',
      icon: MessageSquareCode,
      color: 'text-brand-cyan bg-cyan-50 dark:bg-cyan-950/50',
    },
    {
      label: 'Average Interview Score',
      value: `${(analytics?.averageInterviewScore ?? 0).toFixed(1)} / 10`,
      sub: 'AI rubric average',
      icon: TrendingUp,
      color: 'text-brand-purple bg-purple-50 dark:bg-purple-950/50',
    },
    {
      label: 'Coding Problems Solved',
      value: `${analytics?.codingProblemsSolved ?? 0} / ${analytics?.totalCodingProblems ?? 0}`,
      sub: `${analytics?.codingAccuracyPercent ?? 0}% acceptance`,
      icon: Code2,
      color: 'text-emerald-600 dark:text-emerald-400 bg-emerald-50 dark:bg-emerald-950/50',
    },
    {
      label: 'Resume Compatibility',
      value: `${analytics?.latestResumeScore ?? 0}%`,
      sub: 'Illustrative skill score',
      icon: FileText,
      color: 'text-amber-600 dark:text-amber-400 bg-amber-50 dark:bg-amber-950/50',
    },
  ];

  const upcomingGoals = roadmap?.items?.filter((i) => i.status !== 'COMPLETED').slice(0, 4) || [];

  return (
    <div className="space-y-6">
      {/* Welcome Banner */}
      <div className="card p-6 bg-navy-900 dark:bg-navy-900 border-navy-700 text-white flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <p className="text-xs font-bold uppercase tracking-widest text-brand-cyan mb-1">Welcome back</p>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
            Ready to level up, {user?.fullName?.split(' ')[0]}?
          </h1>
          <p className="mt-1.5 text-sm text-slate-300 max-w-xl">
            Track your mock interview scores, coding progress, and daily preparation roadmap in one place.
          </p>
        </div>
        <div className="flex flex-wrap gap-2.5 shrink-0">
          <Link to="/interviews" className="btn-accent">
            <Sparkles className="h-4 w-4" /> Start Mock Interview
          </Link>
          <Link to="/resume" className="inline-flex items-center gap-2 rounded-xl border border-slate-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-navy-700 transition-colors">
            Analyze Resume
          </Link>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {kpis.map(({ label, value, sub, icon: Icon, color }) => (
          <div key={label} className="card card-hover p-5 flex items-start justify-between gap-3">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">{label}</p>
              <p className="text-2xl font-extrabold text-navy-900 dark:text-white mt-1.5">{value}</p>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{sub}</p>
            </div>
            <div className={`h-10 w-10 rounded-xl flex items-center justify-center shrink-0 ${color}`}>
              <Icon className="h-5 w-5" />
            </div>
          </div>
        ))}
      </div>

      {/* Weekly Graph + Upcoming Goals */}
      <div className="grid lg:grid-cols-3 gap-6">
        <div className="card p-5 lg:col-span-2">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-bold text-navy-900 dark:text-white">Weekly Performance Trend</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">Interview & communication scores (out of 10)</p>
            </div>
            <Link to="/analytics" className="text-xs font-semibold text-brand-cyan hover:underline inline-flex items-center gap-1">
              Full Analytics <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={analytics?.weeklyProgress || []}>
                <defs>
                  <linearGradient id="ivFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#7C3AED" stopOpacity={0.28} />
                    <stop offset="95%" stopColor="#7C3AED" stopOpacity={0} />
                  </linearGradient>
                  <linearGradient id="commFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#06B6D4" stopOpacity={0.25} />
                    <stop offset="95%" stopColor="#06B6D4" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.2)" />
                <XAxis dataKey="label" tick={{ fontSize: 12, fill: '#94A3B8' }} axisLine={false} tickLine={false} />
                <YAxis domain={[0, 10]} tick={{ fontSize: 12, fill: '#94A3B8' }} axisLine={false} tickLine={false} />
                <Tooltip
                  contentStyle={{
                    borderRadius: '12px',
                    border: '1px solid rgba(148,163,184,0.25)',
                    background: '#0F172A',
                    color: '#F8FAFC',
                    fontSize: '12px',
                  }}
                />
                <Area type="monotone" dataKey="interviewScore" name="Interview Score" stroke="#7C3AED" strokeWidth={2.5} fill="url(#ivFill)" />
                <Area type="monotone" dataKey="communicationScore" name="Communication" stroke="#06B6D4" strokeWidth={2.5} fill="url(#commFill)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Upcoming Goals */}
        <div className="card p-5 flex flex-col">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900 dark:text-white flex items-center gap-2">
              <Target className="h-4 w-4 text-brand-purple" /> Upcoming Goals
            </h2>
            <Link to="/roadmap" className="text-xs font-semibold text-brand-cyan hover:underline">Roadmap</Link>
          </div>
          {upcomingGoals.length === 0 ? (
            <div className="flex-1 flex flex-col items-center justify-center text-center py-6 gap-2">
              <CheckCircle2 className="h-8 w-8 text-emerald-500" />
              <p className="text-sm font-semibold text-navy-900 dark:text-white">All caught up!</p>
              <Link to="/roadmap" className="text-xs text-brand-cyan font-semibold hover:underline">
                Generate a new learning plan
              </Link>
            </div>
          ) : (
            <div className="space-y-2.5 flex-1">
              {upcomingGoals.map((item) => (
                <button
                  key={item.id}
                  onClick={() => toggleGoal(item)}
                  className="w-full text-left flex items-start gap-3 p-3 rounded-xl border border-slate-200 dark:border-slate-800 hover:border-brand-cyan transition-colors"
                >
                  {item.status === 'COMPLETED' ? (
                    <CheckCircle2 className="h-4 w-4 text-emerald-500 shrink-0 mt-0.5" />
                  ) : (
                    <Circle className="h-4 w-4 text-slate-400 shrink-0 mt-0.5" />
                  )}
                  <div className="min-w-0 flex-1">
                    <p className="text-xs font-semibold text-brand-purple dark:text-purple-400">Day {item.dayNumber} · {item.category}</p>
                    <p className="text-sm font-semibold text-navy-900 dark:text-white truncate">{item.topicTitle}</p>
                  </div>
                </button>
              ))}
            </div>
          )}
          {roadmap && (
            <div className="mt-4 pt-3 border-t border-slate-100 dark:border-slate-800">
              <div className="flex items-center justify-between text-xs mb-1.5">
                <span className="text-slate-500 dark:text-slate-400 font-medium">Plan completion</span>
                <span className="font-bold text-navy-900 dark:text-white">{roadmap.completionPercent}%</span>
              </div>
              <div className="h-2 rounded-full bg-slate-100 dark:bg-navy-800 overflow-hidden">
                <div className="h-full bg-brand-cyan rounded-full transition-all" style={{ width: `${roadmap.completionPercent}%` }} />
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Recent Interviews + Recommendations */}
      <div className="grid lg:grid-cols-3 gap-6">
        <div className="card p-5 lg:col-span-2 overflow-hidden">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900 dark:text-white">Recent Interview History</h2>
            <Link to="/interviews" className="text-xs font-semibold text-brand-cyan hover:underline">View All</Link>
          </div>
          {sessions.length === 0 ? (
            <p className="text-sm text-slate-500 py-8 text-center">No mock interviews yet. Launch your first one above!</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs uppercase tracking-wider text-slate-400 border-b border-slate-200 dark:border-slate-800">
                    <th className="pb-2.5 pr-4">Role & Type</th>
                    <th className="pb-2.5 pr-4">Difficulty</th>
                    <th className="pb-2.5 pr-4">Status</th>
                    <th className="pb-2.5 text-right">Score</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800/70">
                  {sessions.map((s) => (
                    <tr key={s.id} className="hover:bg-slate-50 dark:hover:bg-navy-800/40">
                      <td className="py-3 pr-4">
                        <p className="font-semibold text-navy-900 dark:text-white">{s.roleName}</p>
                        <p className="text-xs text-slate-500">{s.interviewType} · {s.experienceLevel}</p>
                      </td>
                      <td className="py-3 pr-4">
                        <Badge variant={difficultyBadge(s.difficulty)}>{s.difficulty}</Badge>
                      </td>
                      <td className="py-3 pr-4">
                        <Badge variant={s.status === 'COMPLETED' ? 'emerald' : 'cyan'}>{s.status}</Badge>
                      </td>
                      <td className="py-3 text-right font-bold text-navy-900 dark:text-white">
                        {s.averageScore != null ? `${s.averageScore.toFixed(1)}/10` : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="card p-5 space-y-4">
          <h2 className="text-base font-bold text-navy-900 dark:text-white">Recommended Topics</h2>
          <div className="space-y-2.5">
            {(analytics?.recommendations || []).map((rec, i) => (
              <div key={i} className="rounded-xl bg-slate-50 dark:bg-navy-950 border border-slate-200/70 dark:border-slate-800 p-3.5 text-xs text-slate-700 dark:text-slate-300 leading-relaxed">
                {rec}
              </div>
            ))}
          </div>
          <div className="flex flex-wrap gap-1.5 pt-1">
            {(analytics?.weakTopics?.length ? analytics.weakTopics : ['Spring Boot', 'Multithreading', 'SQL Indexing', 'DSA Patterns']).map((t) => (
              <Link key={t} to="/questions" className="text-xs font-semibold px-2.5 py-1 rounded-full bg-purple-50 text-purple-700 dark:bg-purple-950/60 dark:text-purple-300 hover:opacity-80">
                {t}
              </Link>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
