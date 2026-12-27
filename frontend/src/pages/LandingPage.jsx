import { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  Check,
  ChevronDown,
  Code2,
  FileText,
  Layers,
  Map,
  MessageSquareCode,
  Mic,
  BarChart3,
  ShieldCheck,
  Sparkles,
  Star,
  Github,
  Linkedin,
  Mail,
} from 'lucide-react';
import { BrandLogo } from '../components/common/BrandLogo';
import { ThemeToggle } from '../components/common/ThemeToggle';
import { Badge } from '../components/common/UiElements';

const features = [
  {
    icon: MessageSquareCode,
    title: 'AI Mock Interviews',
    desc: 'Role-specific Technical, HR, Coding, and Behavioral interviews with instant rubric scoring out of 10, strengths, weaknesses, and ideal answers.',
  },
  {
    icon: FileText,
    title: 'Resume Analyzer & JD Match',
    desc: 'Upload PDF resumes to extract skills, spot missing keywords, review projects, and compare directly against real job descriptions.',
  },
  {
    icon: Sparkles,
    title: 'AI Question Generator',
    desc: 'Generate tailored questions across Core Java, Spring Boot, Hibernate, SQL, React.js, JavaScript, and DSA with crisp explanations.',
  },
  {
    icon: Code2,
    title: 'Java Coding Practice',
    desc: 'Practice Easy, Medium, and Hard DSA problems in a clean editor with custom input, test case tracking, and safe sandboxed evaluation.',
  },
  {
    icon: Mic,
    title: 'Communication Coach',
    desc: 'Record spoken HR answers with browser speech recognition, inspect STAR structure, filler words, pace, and grammar suggestions.',
  },
  {
    icon: Map,
    title: 'Personalized Roadmap',
    desc: 'Get a structured 7, 14, or 30-day preparation schedule tailored to your target role, resume gaps, and mock interview scores.',
  },
];

const steps = [
  { num: '01', title: 'Set Your Target Role', desc: 'Pick Java Developer, React Developer, Python, Full Stack, or Software Engineer and upload your resume.' },
  { num: '02', title: 'Practice With AI Rounds', desc: 'Run realistic mock interviews, solve coding problems, and record spoken HR answers at your own pace.' },
  { num: '03', title: 'Close Gaps & Get Hired', desc: 'Track progress with analytics charts and follow your adaptive daily roadmap until you are interview-ready.' },
];

const testimonials = [
  {
    name: 'Riya Deshmukh',
    role: 'Java Backend Engineer',
    quote: 'The Spring Boot and HashMap deep-dive questions paired with instant AI feedback helped me turn hesitant answers into structured explanations.',
  },
  {
    name: 'Karthik Nair',
    role: 'Full Stack Fresher',
    quote: 'Comparing my resume against real JDs showed three missing skills I added to my capstone project before placement week. Huge confidence boost.',
  },
  {
    name: 'Sneha Kulkarni',
    role: 'Frontend Developer',
    quote: 'The communication coach caught my filler words during mock HR rounds and helped me structure every behavioral story cleanly with STAR.',
  },
];

const plans = [
  {
    name: 'Starter',
    price: '$0',
    period: '/month',
    desc: 'Perfect for students starting their interview prep.',
    features: ['3 AI mock interviews / week', 'Resume skill scan & score', 'Core Java & React question bank', '7-day learning roadmap'],
    cta: 'Start Free',
    featured: false,
  },
  {
    name: 'Pro',
    price: '$12',
    period: '/month',
    desc: 'Everything serious job seekers need to ace technical loops.',
    features: ['Unlimited AI mock interviews', 'Resume vs Job Description matching', 'Full DSA coding practice suite', 'Communication STAR & fluency coaching', 'Weekly & monthly analytics'],
    cta: 'Get Started',
    featured: true,
  },
  {
    name: 'Campus / Team',
    price: '$39',
    period: '/month',
    desc: 'Built for placement cells, bootcamps, and study cohorts.',
    features: ['Everything in Pro', 'Admin analytics dashboard', 'Custom question & problem banks', 'Role-based cohort management'],
    cta: 'Try PrepAI Admin',
    featured: false,
  },
];

const faqs = [
  {
    q: 'Do I need an OpenAI or Gemini API key to run PrepAI?',
    a: 'No. When AI_API_KEY is not configured, PrepAI automatically switches to its built-in Intelligent Mock AI service so every interview, evaluation, resume analysis, and roadmap flow works out of the box.',
  },
  {
    q: 'How does the Java coding practice engine execute code safely?',
    a: 'Arbitrary submitted code is never executed inside the Spring Boot JVM. PrepAI ships with a clearly labeled MOCK_SANDBOX evaluator that checks syntax structure and algorithm patterns safely, ready to connect to a containerized judge such as Judge0 in production.',
  },
  {
    q: 'Does the Communication module measure emotions from my voice?',
    a: 'No. PrepAI converts speech to text in your browser and analyzes answer structure (STAR), relevance, grammar, vocabulary, pacing, and filler words only.',
  },
  {
    q: 'Can I connect PrepAI to PostgreSQL?',
    a: 'Yes. The Spring Boot backend targets PostgreSQL by default with 12 normalized tables, foreign keys, and environment variable configuration (DB_URL, DB_USERNAME, DB_PASSWORD).',
  },
];

export function LandingPage() {
  const [openFaq, setOpenFaq] = useState(0);

  return (
    <div className="min-h-screen bg-[#F4F6FA] dark:bg-navy-950 text-slate-900 dark:text-slate-100">
      {/* Public Navbar */}
      <header className="sticky top-0 z-40 bg-white/90 dark:bg-navy-900/90 backdrop-blur-md border-b border-slate-200 dark:border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <BrandLogo />
          <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-slate-600 dark:text-slate-300">
            <a href="#features" className="hover:text-navy-900 dark:hover:text-white transition-colors">Features</a>
            <a href="#how-it-works" className="hover:text-navy-900 dark:hover:text-white transition-colors">How It Works</a>
            <a href="#pricing" className="hover:text-navy-900 dark:hover:text-white transition-colors">Pricing</a>
            <a href="#faq" className="hover:text-navy-900 dark:hover:text-white transition-colors">FAQ</a>
          </nav>
          <div className="flex items-center gap-2.5">
            <ThemeToggle />
            <Link to="/login" className="hidden sm:inline-flex btn-secondary !py-2 !px-4">Sign In</Link>
            <Link to="/register" className="btn-primary !py-2 !px-4">Get Started</Link>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-16 pb-20 lg:pt-24 lg:pb-24">
        <div className="grid lg:grid-cols-12 gap-12 items-center">
          <div className="lg:col-span-7 space-y-6">
            <Badge variant="cyan">
              <Sparkles className="h-3.5 w-3.5" /> AI-Powered Career Preparation Platform
            </Badge>
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold tracking-tight text-navy-900 dark:text-white leading-[1.08]">
              Crack Your Next Interview with{' '}
              <span className="text-brand-purple dark:text-purple-400">AI</span>
            </h1>
            <p className="text-lg text-slate-600 dark:text-slate-300 max-w-2xl leading-relaxed">
              PrepAI helps students, fresh graduates, and software engineers master technical interviews,
              HR rounds, coding challenges, resume optimization, and spoken communication in one
              unified SaaS workspace.
            </p>
            <div className="flex flex-wrap items-center gap-3 pt-2">
              <Link to="/register" className="btn-primary !px-6 !py-3 !text-sm">
                Get Started <ArrowRight className="h-4 w-4" />
              </Link>
              <Link to="/interviews" className="btn-secondary !px-6 !py-3 !text-sm">
                Try Free Mock Interview
              </Link>
            </div>
            <div className="flex flex-wrap items-center gap-x-6 gap-y-2 pt-3 text-xs font-medium text-slate-500 dark:text-slate-400">
              <span className="inline-flex items-center gap-1.5"><Check className="h-4 w-4 text-brand-cyan" /> Instant rubric feedback</span>
              <span className="inline-flex items-center gap-1.5"><Check className="h-4 w-4 text-brand-cyan" /> Resume vs JD matching</span>
              <span className="inline-flex items-center gap-1.5"><Check className="h-4 w-4 text-brand-cyan" /> PostgreSQL + Spring Boot API</span>
            </div>
          </div>

          {/* Clean Product Preview Card */}
          <div className="lg:col-span-5">
            <div className="card p-6 space-y-5 border-slate-200 dark:border-slate-700">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Live Session Preview</p>
                  <h3 className="text-base font-bold text-navy-900 dark:text-white mt-0.5">Java Developer · Technical</h3>
                </div>
                <Badge variant="emerald">Score 8.4 / 10</Badge>
              </div>
              <div className="rounded-xl bg-slate-50 dark:bg-navy-950 p-4 border border-slate-200/70 dark:border-slate-800 space-y-2">
                <p className="text-xs font-semibold text-brand-purple dark:text-purple-300">Question 2 of 5 · Spring Boot</p>
                <p className="text-sm font-medium text-navy-900 dark:text-slate-100">
                  How do you solve the N+1 query problem in Hibernate/JPA without sacrificing API performance?
                </p>
              </div>
              <div className="grid grid-cols-3 gap-3 text-center">
                <div className="rounded-xl bg-slate-50 dark:bg-navy-800/70 p-3">
                  <p className="text-lg font-extrabold text-navy-900 dark:text-white">82%</p>
                  <p className="text-[11px] text-slate-500 dark:text-slate-400">Resume Match</p>
                </div>
                <div className="rounded-xl bg-slate-50 dark:bg-navy-800/70 p-3">
                  <p className="text-lg font-extrabold text-brand-cyan">14</p>
                  <p className="text-[11px] text-slate-500 dark:text-slate-400">Problems Solved</p>
                </div>
                <div className="rounded-xl bg-slate-50 dark:bg-navy-800/70 p-3">
                  <p className="text-lg font-extrabold text-brand-purple dark:text-purple-400">Day 5</p>
                  <p className="text-[11px] text-slate-500 dark:text-slate-400">Roadmap Streak</p>
                </div>
              </div>
              <div className="flex items-center justify-between pt-2 border-t border-slate-200 dark:border-slate-800 text-xs text-slate-500 dark:text-slate-400">
                <span className="inline-flex items-center gap-1.5"><ShieldCheck className="h-4 w-4 text-emerald-500" /> JWT Secured Workspace</span>
                <span className="inline-flex items-center gap-1.5"><BarChart3 className="h-4 w-4 text-brand-cyan" /> Real-time Analytics</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-20 bg-white dark:bg-navy-900/50 border-y border-slate-200 dark:border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="max-w-2xl mb-12">
            <p className="text-xs font-bold uppercase tracking-widest text-brand-cyan mb-2">Platform Capabilities</p>
            <h2 className="text-3xl font-extrabold tracking-tight text-navy-900 dark:text-white">
              Everything you need to go from prep to offer
            </h2>
            <p className="mt-3 text-slate-600 dark:text-slate-300">
              Six tightly connected modules share your skills, resume gaps, and scores so every study session targets what matters most.
            </p>
          </div>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {features.map(({ icon: Icon, title, desc }) => (
              <div key={title} className="card card-hover p-6 flex flex-col gap-3">
                <div className="h-11 w-11 rounded-xl bg-navy-900 dark:bg-brand-purple/20 text-brand-cyan dark:text-purple-300 flex items-center justify-center">
                  <Icon className="h-5 w-5" />
                </div>
                <h3 className="text-base font-bold text-navy-900 dark:text-white">{title}</h3>
                <p className="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">{desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="py-20 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center max-w-2xl mx-auto mb-14">
          <p className="text-xs font-bold uppercase tracking-widest text-brand-purple dark:text-purple-400 mb-2">How It Works</p>
          <h2 className="text-3xl font-extrabold tracking-tight text-navy-900 dark:text-white">
            Three focused steps to interview confidence
          </h2>
        </div>
        <div className="grid md:grid-cols-3 gap-6">
          {steps.map((s) => (
            <div key={s.num} className="card p-6 relative overflow-hidden">
              <span className="text-4xl font-black text-slate-200 dark:text-slate-800">{s.num}</span>
              <h3 className="text-lg font-bold text-navy-900 dark:text-white mt-2">{s.title}</h3>
              <p className="text-sm text-slate-600 dark:text-slate-300 mt-2 leading-relaxed">{s.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Testimonials */}
      <section className="py-20 bg-white dark:bg-navy-900/50 border-y border-slate-200 dark:border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-end justify-between gap-4 mb-10 flex-wrap">
            <div>
              <p className="text-xs font-bold uppercase tracking-widest text-brand-cyan mb-2">Testimonials</p>
              <h2 className="text-3xl font-extrabold tracking-tight text-navy-900 dark:text-white">Trusted by ambitious graduates</h2>
            </div>
            <div className="inline-flex items-center gap-1 text-amber-400">
              {[...Array(5)].map((_, i) => <Star key={i} className="h-4 w-4 fill-current" />)}
              <span className="ml-2 text-xs font-semibold text-slate-600 dark:text-slate-300">Illustrative learner stories</span>
            </div>
          </div>
          <div className="grid md:grid-cols-3 gap-6">
            {testimonials.map((t) => (
              <div key={t.name} className="card p-6 flex flex-col justify-between gap-5">
                <p className="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">“{t.quote}”</p>
                <div className="flex items-center gap-3 pt-3 border-t border-slate-100 dark:border-slate-800">
                  <div className="h-9 w-9 rounded-full bg-navy-900 dark:bg-brand-purple text-white text-xs font-bold flex items-center justify-center">
                    {t.name[0]}
                  </div>
                  <div>
                    <p className="text-sm font-bold text-navy-900 dark:text-white">{t.name}</p>
                    <p className="text-xs text-slate-500 dark:text-slate-400">{t.role}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Pricing */}
      <section id="pricing" className="py-20 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center max-w-2xl mx-auto mb-14">
          <p className="text-xs font-bold uppercase tracking-widest text-brand-purple dark:text-purple-400 mb-2">Pricing</p>
          <h2 className="text-3xl font-extrabold tracking-tight text-navy-900 dark:text-white">Simple, transparent plans</h2>
          <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">Sample SaaS pricing tiers for portfolio demonstration.</p>
        </div>
        <div className="grid md:grid-cols-3 gap-6 items-stretch">
          {plans.map((p) => (
            <div
              key={p.name}
              className={`card p-7 flex flex-col justify-between ${
                p.featured ? 'border-2 border-brand-purple dark:border-brand-cyan shadow-card-hover' : ''
              }`}
            >
              <div>
                <div className="flex items-center justify-between">
                  <h3 className="text-lg font-bold text-navy-900 dark:text-white">{p.name}</h3>
                  {p.featured && <Badge variant="purple">Most Popular</Badge>}
                </div>
                <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">{p.desc}</p>
                <div className="mt-5 flex items-baseline gap-1">
                  <span className="text-4xl font-extrabold text-navy-900 dark:text-white">{p.price}</span>
                  <span className="text-sm text-slate-500">{p.period}</span>
                </div>
                <ul className="mt-6 space-y-3">
                  {p.features.map((f) => (
                    <li key={f} className="flex items-start gap-2.5 text-sm text-slate-600 dark:text-slate-300">
                      <Check className="h-4 w-4 text-brand-cyan shrink-0 mt-0.5" />
                      <span>{f}</span>
                    </li>
                  ))}
                </ul>
              </div>
              <Link
                to="/register"
                className={`mt-8 w-full ${p.featured ? 'btn-primary' : 'btn-secondary'}`}
              >
                {p.cta}
              </Link>
            </div>
          ))}
        </div>
      </section>

      {/* FAQ */}
      <section id="faq" className="py-20 bg-white dark:bg-navy-900/50 border-t border-slate-200 dark:border-slate-800">
        <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-10">
            <p className="text-xs font-bold uppercase tracking-widest text-brand-cyan mb-2">FAQ</p>
            <h2 className="text-3xl font-extrabold tracking-tight text-navy-900 dark:text-white">Frequently asked questions</h2>
          </div>
          <div className="space-y-3">
            {faqs.map((item, idx) => (
              <div key={item.q} className="card overflow-hidden">
                <button
                  onClick={() => setOpenFaq(openFaq === idx ? -1 : idx)}
                  className="w-full px-5 py-4 text-left flex items-center justify-between gap-4"
                >
                  <span className="text-sm font-bold text-navy-900 dark:text-white">{item.q}</span>
                  <ChevronDown className={`h-4 w-4 text-slate-400 shrink-0 transition-transform ${openFaq === idx ? 'rotate-180' : ''}`} />
                </button>
                {openFaq === idx && (
                  <div className="px-5 pb-4 text-sm text-slate-600 dark:text-slate-300 leading-relaxed border-t border-slate-100 dark:border-slate-800 pt-3">
                    {item.a}
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-navy-900 text-slate-300 py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col md:flex-row items-start md:items-center justify-between gap-8">
          <div className="space-y-2">
            <div className="flex items-center gap-2 text-white font-extrabold text-lg">
              <Layers className="h-5 w-5 text-brand-cyan" />
              Prep<span className="text-brand-cyan">AI</span>
            </div>
            <p className="text-xs text-slate-400 max-w-sm">
              AI-Powered Interview Preparation Platform built with React, Spring Boot, JWT Security, and PostgreSQL.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-6 text-sm">
            <a href="#features" className="hover:text-white">Features</a>
            <a href="#pricing" className="hover:text-white">Pricing</a>
            <Link to="/login" className="hover:text-white">Sign In</Link>
            <Link to="/register" className="hover:text-white">Register</Link>
          </div>
          <div className="flex items-center gap-3">
            <a href="mailto:hello@prepai.dev" className="h-9 w-9 rounded-lg bg-navy-800 hover:bg-navy-700 flex items-center justify-center" aria-label="Email">
              <Mail className="h-4 w-4" />
            </a>
            <a href="https://github.com" target="_blank" rel="noreferrer" className="h-9 w-9 rounded-lg bg-navy-800 hover:bg-navy-700 flex items-center justify-center" aria-label="GitHub">
              <Github className="h-4 w-4" />
            </a>
            <a href="https://linkedin.com" target="_blank" rel="noreferrer" className="h-9 w-9 rounded-lg bg-navy-800 hover:bg-navy-700 flex items-center justify-center" aria-label="LinkedIn">
              <Linkedin className="h-4 w-4" />
            </a>
          </div>
        </div>
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-8 pt-6 border-t border-slate-800 text-xs text-slate-500 flex flex-wrap justify-between gap-2">
          <span>© {new Date().getFullYear()} PrepAI. Built for software engineering portfolios.</span>
          <span>Spring Boot 3 · React 18 · PostgreSQL</span>
        </div>
      </footer>
    </div>
  );
}
