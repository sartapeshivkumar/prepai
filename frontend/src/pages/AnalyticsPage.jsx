import { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import { analyticsService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const PIE_COLORS = ['#06B6D4', '#CBD5E1'];

export function AnalyticsPage() {
  const [data, setData] = useState(null);
  const [range, setRange] = useState('weekly');
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  useEffect(() => {
    analyticsService.getAnalytics()
      .then(setData)
      .catch((err) => showToast(getErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner label="Computing performance analytics..." />;

  const trend = range === 'weekly' ? data?.weeklyProgress || [] : data?.monthlyProgress || [];
  const solved = data?.codingProblemsSolved || 0;
  const remaining = Math.max(0, (data?.totalCodingProblems || 0) - solved);
  const codingPie = [
    { name: 'Solved', value: solved },
    { name: 'Remaining', value: remaining },
  ];

  return (
    <div className="space-y-6">
      <PageHeader
        title="Performance Analytics"
        subtitle="Track interview mastery, technical topic strength, communication progress, and coding accuracy."
        action={
          <div className="inline-flex rounded-xl bg-white dark:bg-navy-900 border border-slate-200 dark:border-slate-700 p-1">
            <button
              onClick={() => setRange('weekly')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${range === 'weekly' ? 'bg-navy-900 text-white dark:bg-brand-purple' : 'text-slate-600 dark:text-slate-300'}`}
            >
              Weekly
            </button>
            <button
              onClick={() => setRange('monthly')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${range === 'monthly' ? 'bg-navy-900 text-white dark:bg-brand-purple' : 'text-slate-600 dark:text-slate-300'}`}
            >
              Monthly
            </button>
          </div>
        }
      />

      {/* Metric strip */}
      <div className="grid grid-cols-2 lg:grid-cols-5 gap-4">
        {[
          { label: 'Interviews', value: data?.totalInterviewsCompleted ?? 0 },
          { label: 'Avg Score', value: `${(data?.averageInterviewScore ?? 0).toFixed(1)}/10` },
          { label: 'Comm. Score', value: `${(data?.communicationAvgScore ?? 0).toFixed(1)}/10` },
          { label: 'Coding Accuracy', value: `${data?.codingAccuracyPercent ?? 0}%` },
          { label: 'Roadmap Progress', value: `${data?.roadmapCompletedTopics ?? 0}/${data?.roadmapTotalTopics ?? 0}` },
        ].map((m) => (
          <div key={m.label} className="card p-4">
            <p className="text-[11px] font-bold uppercase tracking-wider text-slate-400">{m.label}</p>
            <p className="text-2xl font-extrabold text-navy-900 dark:text-white mt-1">{m.value}</p>
          </div>
        ))}
      </div>

      {/* Main Charts */}
      <div className="grid lg:grid-cols-3 gap-6">
        <div className="card p-5 lg:col-span-2">
          <h2 className="text-base font-bold text-navy-900 dark:text-white mb-4">
            {range === 'weekly' ? 'Weekly' : 'Monthly'} Score Trajectory
          </h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.2)" />
                <XAxis dataKey="label" tick={{ fontSize: 12, fill: '#94A3B8' }} />
                <YAxis domain={[0, 10]} tick={{ fontSize: 12, fill: '#94A3B8' }} />
                <Tooltip contentStyle={{ borderRadius: '12px', background: '#0F172A', color: '#fff', border: 'none', fontSize: '12px' }} />
                <Legend />
                <Line type="monotone" dataKey="interviewScore" name="Interview Score" stroke="#7C3AED" strokeWidth={2.5} dot={{ r: 4 }} />
                <Line type="monotone" dataKey="communicationScore" name="Communication" stroke="#06B6D4" strokeWidth={2.5} dot={{ r: 4 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5 flex flex-col">
          <h2 className="text-base font-bold text-navy-900 dark:text-white mb-2">Coding Completion</h2>
          <p className="text-xs text-slate-500 mb-2">{solved} of {data?.totalCodingProblems ?? 0} problems accepted</p>
          <div className="h-60 flex-1">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={codingPie} cx="50%" cy="50%" innerRadius={58} outerRadius={82} paddingAngle={4} dataKey="value">
                  {codingPie.map((entry, idx) => <Cell key={entry.name} fill={PIE_COLORS[idx]} />)}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Technical Skills Bar + Strong/Weak */}
      <div className="grid lg:grid-cols-3 gap-6">
        <div className="card p-5 lg:col-span-2">
          <h2 className="text-base font-bold text-navy-900 dark:text-white mb-4">Technical Skills Performance (%)</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data?.technicalSkills || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.2)" />
                <XAxis dataKey="category" tick={{ fontSize: 11, fill: '#94A3B8' }} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 12, fill: '#94A3B8' }} />
                <Tooltip contentStyle={{ borderRadius: '12px', background: '#0F172A', color: '#fff', border: 'none', fontSize: '12px' }} />
                <Bar dataKey="score" name="Score %" fill="#7C3AED" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5 space-y-5">
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-emerald-600 mb-2">Strong Topics</h3>
            <div className="flex flex-wrap gap-1.5">
              {data?.strongTopics?.length ? data.strongTopics.map((t) => <Badge key={t} variant="emerald">{t}</Badge>)
                : <span className="text-xs text-slate-500">Complete more mock answers to unlock.</span>}
            </div>
          </div>
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-amber-600 mb-2">Weak Topics</h3>
            <div className="flex flex-wrap gap-1.5">
              {data?.weakTopics?.length ? data.weakTopics.map((t) => <Badge key={t} variant="amber">{t}</Badge>)
                : <span className="text-xs text-slate-500">No weak spots flagged yet!</span>}
            </div>
          </div>
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">AI Recommendations</h3>
            <ul className="space-y-2 text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
              {(data?.recommendations || []).map((rec, i) => <li key={i}>→ {rec}</li>)}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
