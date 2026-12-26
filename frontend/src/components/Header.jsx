export default function Header({ disclaimer }) {
  return (
    <header className="bg-navy-900 text-white border-b-4 border-brass-500 shadow-sm">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 py-5 sm:py-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <div className="w-11 h-11 rounded-xl bg-navy-800 border border-brass-400/50 flex items-center justify-center shrink-0">
            <svg
              className="w-6 h-6 text-brass-400"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              aria-hidden="true"
            >
              <circle cx="12" cy="12" r="9" />
              <path d="M16.24 7.76l-2.12 6.36-6.36 2.12 2.12-6.36 6.36-2.12z" />
            </svg>
          </div>
          <div>
            <h1 className="text-xl sm:text-2xl font-extrabold tracking-tight">
              ExportPath<span className="text-brass-400">AI</span>
            </h1>
            <p className="text-xs sm:text-sm text-navy-100/80">
              Export Readiness Checker for Indian MSMEs
            </p>
          </div>
        </div>

        <span className="inline-flex items-center gap-2 self-start sm:self-center rounded-full bg-brass-500/15 border border-brass-400/40 px-3 py-1 text-xs font-medium text-brass-200">
          <span className="w-1.5 h-1.5 rounded-full bg-brass-400" aria-hidden="true" />
          Demo Compliance Rules
        </span>
      </div>

      {disclaimer && (
        <div className="bg-navy-950/70 border-t border-white/10">
          <div className="max-w-6xl mx-auto px-4 sm:px-6 py-2 text-xs text-navy-100/80">
            <span className="font-semibold text-brass-400">Demo Data Notice:</span> {disclaimer}
          </div>
        </div>
      )}
    </header>
  );
}
