import { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { Plus, Trash2, Users, MessageSquareCode, Code2, FileText, ShieldCheck } from 'lucide-react';
import { adminService, codingService, questionService } from '../services';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader, difficultyBadge } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

export function AdminDashboardPage() {
  const [tab, setTab] = useState('overview'); // overview | users | questions | coding
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);

  const [newQ, setNewQ] = useState({
    technology: 'Core Java',
    roleName: 'Java Developer',
    experienceLevel: 'Fresher',
    difficulty: 'Intermediate',
    interviewType: 'Technical',
    questionText: '',
    sampleAnswer: '',
    explanation: '',
  });

  const [newProb, setNewProb] = useState({
    title: '',
    difficulty: 'Easy',
    category: 'Arrays',
    description: '',
    constraintsText: '',
    starterCode: 'class Solution {\n    public int solve(int[] nums) {\n        return 0;\n    }\n}',
    solutionHints: '',
    testCasesJson: '[{"input":"[1,2,3]","expected":"3"}]',
    expectedKeywords: 'for,return',
  });

  const { showToast } = useToast();

  const loadAll = async () => {
    try {
      const [st, us, qs, ps] = await Promise.all([
        adminService.getStats(),
        adminService.listUsers(),
        questionService.listQuestions(),
        codingService.listProblems(),
      ]);
      setStats(st);
      setUsers(us);
      setQuestions(qs);
      setProblems(ps);
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const toggleUserActive = async (u) => {
    try {
      const updated = await adminService.updateUser(u.id, { active: !u.active });
      setUsers((prev) => prev.map((x) => (x.id === u.id ? updated : x)));
      showToast(`User ${updated.active ? 'activated' : 'deactivated'}.`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const toggleUserRole = async (u) => {
    const nextRole = u.role === 'ADMIN' ? 'STUDENT' : 'ADMIN';
    try {
      const updated = await adminService.updateUser(u.id, { role: nextRole });
      setUsers((prev) => prev.map((x) => (x.id === u.id ? updated : x)));
      showToast(`Updated role to ${updated.role}.`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const addQuestion = async (e) => {
    e.preventDefault();
    try {
      const created = await adminService.createQuestion(newQ);
      setQuestions((prev) => [created, ...prev]);
      setNewQ({ ...newQ, questionText: '', sampleAnswer: '', explanation: '' });
      showToast('Question added to bank!', 'success');
      loadAll();
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const removeQuestion = async (id) => {
    try {
      await adminService.deleteQuestion(id);
      setQuestions((prev) => prev.filter((q) => q.id !== id));
      showToast('Question removed.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const addProblem = async (e) => {
    e.preventDefault();
    try {
      await adminService.createCodingProblem(newProb);
      setNewProb({ ...newProb, title: '', description: '', constraintsText: '', solutionHints: '' });
      showToast('Coding problem created!', 'success');
      loadAll();
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  const removeProblem = async (id) => {
    try {
      await adminService.deleteCodingProblem(id);
      setProblems((prev) => prev.filter((p) => p.id !== id));
      showToast('Coding problem deleted.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading admin console..." />;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Admin Panel"
        subtitle="Manage platform users, question banks, coding challenges, and system-wide analytics."
        badge={<Badge variant="purple"><ShieldCheck className="h-3.5 w-3.5" /> ADMIN</Badge>}
        action={
          <div className="inline-flex rounded-xl bg-white dark:bg-navy-900 border border-slate-200 dark:border-slate-700 p-1 flex-wrap">
            {['overview', 'users', 'questions', 'coding'].map((t) => (
              <button
                key={t}
                onClick={() => setTab(t)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold capitalize transition-colors ${
                  tab === t ? 'bg-navy-900 text-white dark:bg-brand-cyan' : 'text-slate-600 dark:text-slate-300'
                }`}
              >
                {t}
              </button>
            ))}
          </div>
        }
      />

      {tab === 'overview' && (
        <div className="space-y-6">
          <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {[
              { label: 'Total Users', value: stats?.totalUsers ?? 0, sub: `${stats?.activeUsers ?? 0} active`, icon: Users },
              { label: 'Mock Interviews', value: stats?.totalInterviews ?? 0, sub: `Avg ${stats?.averagePlatformScore ?? 0}/10`, icon: MessageSquareCode },
              { label: 'Coding Problems', value: stats?.totalCodingProblems ?? 0, sub: `${stats?.acceptedSubmissions ?? 0}/${stats?.totalCodingSubmissions ?? 0} accepted`, icon: Code2 },
              { label: 'Resumes Analyzed', value: stats?.totalResumesAnalyzed ?? 0, sub: `${stats?.totalBankQuestions ?? 0} bank questions`, icon: FileText },
            ].map(({ label, value, sub, icon: Icon }) => (
              <div key={label} className="card p-5 flex items-start justify-between">
                <div>
                  <p className="text-xs font-bold uppercase tracking-wider text-slate-400">{label}</p>
                  <p className="text-2xl font-extrabold text-navy-900 dark:text-white mt-1">{value}</p>
                  <p className="text-xs text-slate-500 mt-0.5">{sub}</p>
                </div>
                <div className="h-10 w-10 rounded-xl bg-navy-900 dark:bg-brand-purple/20 text-brand-cyan flex items-center justify-center">
                  <Icon className="h-5 w-5" />
                </div>
              </div>
            ))}
          </div>

          <div className="grid lg:grid-cols-2 gap-6">
            <div className="card p-5">
              <h2 className="text-base font-bold text-navy-900 dark:text-white mb-4">Interviews by Job Role</h2>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={stats?.interviewsByRole || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.2)" />
                    <XAxis dataKey="role" tick={{ fontSize: 11, fill: '#94A3B8' }} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#94A3B8' }} />
                    <Tooltip contentStyle={{ borderRadius: '12px', background: '#0F172A', color: '#fff', border: 'none', fontSize: '12px' }} />
                    <Bar dataKey="count" fill="#7C3AED" radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="card p-5">
              <h2 className="text-base font-bold text-navy-900 dark:text-white mb-4">Coding Submissions by Status</h2>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={stats?.submissionsByStatus || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.2)" />
                    <XAxis dataKey="label" tick={{ fontSize: 11, fill: '#94A3B8' }} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#94A3B8' }} />
                    <Tooltip contentStyle={{ borderRadius: '12px', background: '#0F172A', color: '#fff', border: 'none', fontSize: '12px' }} />
                    <Bar dataKey="count" fill="#06B6D4" radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>
        </div>
      )}

      {tab === 'users' && (
        <div className="card p-5 overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase tracking-wider text-slate-400 border-b border-slate-200 dark:border-slate-800">
                <th className="pb-3 pr-4">User</th>
                <th className="pb-3 pr-4">Role</th>
                <th className="pb-3 pr-4">Status</th>
                <th className="pb-3 pr-4">Progress</th>
                <th className="pb-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="py-3 pr-4">
                    <p className="font-semibold text-navy-900 dark:text-white">{u.fullName}</p>
                    <p className="text-xs text-slate-500">{u.email}</p>
                  </td>
                  <td className="py-3 pr-4">
                    <Badge variant={u.role === 'ADMIN' ? 'purple' : 'slate'}>{u.role}</Badge>
                  </td>
                  <td className="py-3 pr-4">
                    <Badge variant={u.active ? 'emerald' : 'rose'}>{u.active ? 'Active' : 'Inactive'}</Badge>
                  </td>
                  <td className="py-3 pr-4 text-xs text-slate-500">
                    {u.interviewsCompleted} interviews · {u.problemsSolved} solved
                  </td>
                  <td className="py-3 text-right space-x-2 whitespace-nowrap">
                    <button onClick={() => toggleUserRole(u)} className="btn-secondary !py-1.5 !px-3 !text-xs">
                      Toggle Role
                    </button>
                    <button onClick={() => toggleUserActive(u)} className="btn-secondary !py-1.5 !px-3 !text-xs">
                      {u.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'questions' && (
        <div className="space-y-6">
          <form onSubmit={addQuestion} className="card p-5 space-y-4">
            <h3 className="text-base font-bold text-navy-900 dark:text-white flex items-center gap-2">
              <Plus className="h-4 w-4 text-brand-cyan" /> Add Bank Question
            </h3>
            <div className="grid sm:grid-cols-3 gap-3">
              <input className="input-field" placeholder="Technology (e.g., Spring Boot)" required value={newQ.technology} onChange={(e) => setNewQ({ ...newQ, technology: e.target.value })} />
              <select className="input-field" value={newQ.difficulty} onChange={(e) => setNewQ({ ...newQ, difficulty: e.target.value })}>
                <option>Beginner</option><option>Intermediate</option><option>Advanced</option>
              </select>
              <select className="input-field" value={newQ.interviewType} onChange={(e) => setNewQ({ ...newQ, interviewType: e.target.value })}>
                <option>Technical</option><option>HR</option><option>Coding</option><option>Behavioral</option>
              </select>
            </div>
            <input className="input-field" required placeholder="Question text..." value={newQ.questionText} onChange={(e) => setNewQ({ ...newQ, questionText: e.target.value })} />
            <textarea className="input-field" rows={2} placeholder="Sample ideal answer..." value={newQ.sampleAnswer} onChange={(e) => setNewQ({ ...newQ, sampleAnswer: e.target.value })} />
            <button type="submit" className="btn-primary">Add Question</button>
          </form>

          <div className="space-y-2.5">
            {questions.map((q) => (
              <div key={q.id} className="card p-4 flex items-center justify-between gap-4">
                <div className="min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <Badge variant="purple">{q.technology}</Badge>
                    <Badge variant={difficultyBadge(q.difficulty)}>{q.difficulty}</Badge>
                  </div>
                  <p className="text-sm font-semibold text-navy-900 dark:text-white truncate">{q.questionText}</p>
                </div>
                <button onClick={() => removeQuestion(q.id)} className="p-2 text-slate-400 hover:text-rose-500" title="Delete question">
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'coding' && (
        <div className="space-y-6">
          <form onSubmit={addProblem} className="card p-5 space-y-4">
            <h3 className="text-base font-bold text-navy-900 dark:text-white flex items-center gap-2">
              <Plus className="h-4 w-4 text-brand-cyan" /> Add Coding Problem
            </h3>
            <div className="grid sm:grid-cols-3 gap-3">
              <input className="input-field" required placeholder="Title" value={newProb.title} onChange={(e) => setNewProb({ ...newProb, title: e.target.value })} />
              <select className="input-field" value={newProb.difficulty} onChange={(e) => setNewProb({ ...newProb, difficulty: e.target.value })}>
                <option>Easy</option><option>Medium</option><option>Hard</option>
              </select>
              <select className="input-field" value={newProb.category} onChange={(e) => setNewProb({ ...newProb, category: e.target.value })}>
                <option>Arrays</option><option>Strings</option><option>Linked Lists</option><option>Sorting</option><option>Searching</option><option>Recursion</option><option>Dynamic Programming</option>
              </select>
            </div>
            <textarea className="input-field" rows={2} required placeholder="Problem description..." value={newProb.description} onChange={(e) => setNewProb({ ...newProb, description: e.target.value })} />
            <textarea className="input-field font-mono text-xs" rows={3} required value={newProb.starterCode} onChange={(e) => setNewProb({ ...newProb, starterCode: e.target.value })} />
            <button type="submit" className="btn-primary">Create Coding Problem</button>
          </form>

          <div className="space-y-2.5">
            {problems.map((p) => (
              <div key={p.id} className="card p-4 flex items-center justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2 mb-1">
                    <Badge variant={difficultyBadge(p.difficulty)}>{p.difficulty}</Badge>
                    <Badge variant="purple">{p.category}</Badge>
                  </div>
                  <p className="text-sm font-bold text-navy-900 dark:text-white">{p.title}</p>
                </div>
                <button onClick={() => removeProblem(p.id)} className="p-2 text-slate-400 hover:text-rose-500" title="Delete problem">
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
