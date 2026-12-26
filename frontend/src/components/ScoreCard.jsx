const LEVEL_META = {
  'Export Ready': {
    badge: 'bg-emerald-500/20 text-emerald-200 border-emerald-400/40',
    ring: '#34D399',
    summary: 'Core documentation is in place. Confirm buyer-specific terms and book your shipment.'
  },
  'Developing Readiness': {
    badge: 'bg-brass-500/20 text-brass-200 border-brass-400/50',
    ring: '#D8B465',
    summary: 'Good foundation. Close the high-priority gaps below before filing your shipping bill.'
  },
  'Early Stage': {
    badge: 'bg-red-500/20 text-red-200 border-red-400/40',
    ring: '#F87171',
    summary: 'Key export registrations or compliance documents are missing. Start with Critical items.'
  }
};

export default function ScoreCard({ assessment }) {
  const meta = LEVEL_META[assessment.readinessLevel] || LEVEL_META['Developing Readiness'];
  const radius = 52;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (assessment.score / 100) * circumference;

  return (
    <div className="bg-navy-900 text-white rounded-2xl border border-navy-700 shadow-md p-5 sm:p-6">
      <div className="flex flex-col md:flex-row md:items-center gap-6">
        <div className="relative w-32 h-32 shrink-0 self-center md:self-auto">
          <svg className="w-32 h-32 -rotate-90" viewBox="0 0 120 120" aria-hidden="true">
            <circle
              cx="60"
              cy="60"
              r={radius}
              stroke="rgba(255,255,255,0.12)"
              strokeWidth="10"
              fill="none"
            />
            <circle
              cx="60"
              cy="60"
              r={radius}
              stroke={meta.ring}
              strokeWidth="10"
              strokeLinecap="round"
              fill="none"
              strokeDasharray={circumference}
              strokeDashoffset={offset}
              className="transition-all duration-700 ease-out"
            />
          </svg>
          <div className="absolute inset-0 flex flex-col items-center justify-center">
            <span className="text-3xl font-extrabold leading-none">{assessment.score}</span>
            <span className="text-[11px] uppercase tracking-wider text-navy-100/70 mt-1">
              / 100
            </span>
          </div>
        </div>

        <div className="flex-1 min-w-0 space-y-3 text-center md:text-left">
          <div className="flex flex-wrap items-center justify-center md:justify-start gap-2.5">
            <span
              className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-bold border ${meta.badge}`}
            >
              {assessment.readinessLevel}
            </span>
            <span className="text-xs text-navy-100/70">
              Report #{assessment.id} · Demo Rules
            </span>
          </div>

          <div>
            <h2 className="text-xl sm:text-2xl font-extrabold tracking-tight">
              {assessment.companyName}
            </h2>
            <p className="text-sm text-brass-400 font-medium mt-0.5">
              {assessment.product} → {assessment.targetCountry}
            </p>
          </div>

          <p className="text-sm text-navy-100/80 max-w-2xl">{meta.summary}</p>

          <div className="grid grid-cols-3 gap-3 pt-1">
            <div className="rounded-xl bg-navy-800/80 border border-white/10 px-3 py-2.5">
              <div className="text-[11px] uppercase tracking-wider text-navy-100/60">Held</div>
              <div className="text-lg font-bold text-white">
                {assessment.documentsHeldCount}/{assessment.totalDocuments}
              </div>
            </div>
            <div className="rounded-xl bg-navy-800/80 border border-white/10 px-3 py-2.5">
              <div className="text-[11px] uppercase tracking-wider text-navy-100/60">Missing</div>
              <div className="text-lg font-bold text-brass-400">
                {assessment.missingDocuments.length}
              </div>
            </div>
            <div className="rounded-xl bg-navy-800/80 border border-white/10 px-3 py-2.5">
              <div className="text-[11px] uppercase tracking-wider text-navy-100/60">Critical</div>
              <div className="text-lg font-bold text-red-300">
                {assessment.missingDocuments.filter((d) => d.priority === 'CRITICAL').length}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
