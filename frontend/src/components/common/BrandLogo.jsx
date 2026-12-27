import { Link } from 'react-router-dom';
import logo from '../../assets/prepai-logo.svg';

export function BrandLogo({ to = '/', showTag = false }) {
  return (
    <Link to={to} className="inline-flex items-center gap-2.5 group shrink-0">
      <img src={logo} alt="PrepAI" className="h-9 w-9 rounded-xl shadow-sm" />
      <div className="flex flex-col leading-none">
        <span className="text-lg font-extrabold tracking-tight text-navy-900 dark:text-white">
          Prep<span className="text-brand-cyan">AI</span>
        </span>
        {showTag && (
          <span className="text-[10px] font-semibold uppercase tracking-widest text-slate-500 dark:text-slate-400">
            Interview OS
          </span>
        )}
      </div>
    </Link>
  );
}
