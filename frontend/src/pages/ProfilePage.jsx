import { useEffect, useState } from 'react';
import { Save } from 'lucide-react';
import { profileService } from '../services';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { useToast } from '../context/ToastContext';
import { Badge, LoadingSpinner, PageHeader } from '../components/common/UiElements';
import { getErrorMessage } from '../services/api';

const ROLES = ['Java Developer', 'React Developer', 'Python Developer', 'Full Stack Developer', 'Software Engineer'];
const EXPERIENCE = ['Fresher', '1–2 years', '3–5 years'];

export function ProfilePage() {
  const [form, setForm] = useState(null);
  const [skillsText, setSkillsText] = useState('');
  const [saving, setSaving] = useState(false);
  const { updateLocalUser } = useAuth();
  const { setTheme } = useTheme();
  const { showToast } = useToast();

  useEffect(() => {
    profileService.getProfile()
      .then((p) => {
        setForm(p);
        setSkillsText((p.skills || []).join(', '));
      })
      .catch((err) => showToast(getErrorMessage(err), 'error'));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await profileService.updateProfile({
        fullName: form.fullName,
        targetJobRole: form.targetJobRole,
        experienceLevel: form.experienceLevel,
        bio: form.bio || '',
        skills: skillsText,
        education: form.education || '',
        githubUrl: form.githubUrl || '',
        linkedinUrl: form.linkedinUrl || '',
        dailyGoalMinutes: Number(form.dailyGoalMinutes) || 60,
        themePreference: form.themePreference || 'light',
      });
      setForm(updated);
      setSkillsText((updated.skills || []).join(', '));
      updateLocalUser({ fullName: updated.fullName });
      if (updated.themePreference) setTheme(updated.themePreference);
      showToast('Profile saved!', 'success');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  if (!form) return <LoadingSpinner label="Loading profile..." />;

  return (
    <div className="max-w-3xl space-y-6">
      <PageHeader
        title="Profile & Settings"
        subtitle="Personalize your target role, skills, study goal, and workspace preferences."
        badge={<Badge variant={form.aiMode === 'LIVE' ? 'emerald' : 'cyan'}>AI Mode: {form.aiMode}</Badge>}
      />

      <form onSubmit={handleSave} className="card p-6 space-y-5">
        <div className="grid sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">Full Name</label>
            <input className="input-field" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Email (Read-only)</label>
            <input className="input-field opacity-60 cursor-not-allowed" disabled value={form.email} />
          </div>
          <div>
            <label className="label-text">Target Job Role</label>
            <select className="input-field" value={form.targetJobRole} onChange={(e) => setForm({ ...form, targetJobRole: e.target.value })}>
              {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Experience Level</label>
            <select className="input-field" value={form.experienceLevel || 'Fresher'} onChange={(e) => setForm({ ...form, experienceLevel: e.target.value })}>
              {EXPERIENCE.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Daily Study Goal (minutes)</label>
            <input type="number" min={15} max={480} className="input-field" value={form.dailyGoalMinutes} onChange={(e) => setForm({ ...form, dailyGoalMinutes: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Default Theme</label>
            <select className="input-field" value={form.themePreference || 'light'} onChange={(e) => setForm({ ...form, themePreference: e.target.value })}>
              <option value="light">Light Mode</option>
              <option value="dark">Dark Mode</option>
            </select>
          </div>
        </div>

        <div>
          <label className="label-text">Skills (comma-separated)</label>
          <input className="input-field" placeholder="Java, Spring Boot, React, SQL, Git" value={skillsText} onChange={(e) => setSkillsText(e.target.value)} />
        </div>

        <div>
          <label className="label-text">Education</label>
          <input className="input-field" placeholder="B.Tech Computer Science" value={form.education || ''} onChange={(e) => setForm({ ...form, education: e.target.value })} />
        </div>

        <div>
          <label className="label-text">Bio</label>
          <textarea rows={3} className="input-field" value={form.bio || ''} onChange={(e) => setForm({ ...form, bio: e.target.value })} />
        </div>

        <div className="grid sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">GitHub URL</label>
            <input className="input-field" placeholder="https://github.com/username" value={form.githubUrl || ''} onChange={(e) => setForm({ ...form, githubUrl: e.target.value })} />
          </div>
          <div>
            <label className="label-text">LinkedIn URL</label>
            <input className="input-field" placeholder="https://linkedin.com/in/username" value={form.linkedinUrl || ''} onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })} />
          </div>
        </div>

        <button type="submit" disabled={saving} className="btn-primary">
          <Save className="h-4 w-4" /> {saving ? 'Saving...' : 'Save Changes'}
        </button>
      </form>
    </div>
  );
}
