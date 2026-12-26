const PRIORITY_BADGE = {
  CRITICAL: 'bg-red-100 text-red-800 border-red-200',
  HIGH: 'bg-amber-100 text-amber-800 border-amber-200',
  MEDIUM: 'bg-navy-100 text-navy-800 border-navy-200',
  LOW: 'bg-slate-100 text-slate-700 border-slate-200'
};

export default function MissingDocuments({ missingDocuments }) {
  return (
    <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 sm:p-6">
      <div className="flex items-center justify-between gap-2 mb-4">
        <h3 className="text-base sm:text-lg font-bold text-navy-900">
          Missing Documents by Priority
        </h3>
        <span className="text-xs font-medium text-slate-500">
          {missingDocuments.length} action item{missingDocuments.length === 1 ? '' : 's'}
        </span>
      </div>

      {missingDocuments.length === 0 ? (
        <div className="rounded-xl bg-emerald-50 border border-emerald-200 p-5 text-sm text-emerald-900">
          <p className="font-bold">All demo checklist documents are held!</p>
          <p className="mt-1 text-emerald-800">
            Verify destination-specific customs rules and buyer contracts before dispatch.
          </p>
        </div>
      ) : (
        <ol className="space-y-3">
          {missingDocuments.map((doc, idx) => (
            <li
              key={doc.docCode}
              className="rounded-xl border border-slate-200 bg-slate-50/60 p-4 space-y-2"
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div className="flex items-start gap-2.5 min-w-0">
                  <span className="w-6 h-6 rounded-full bg-navy-900 text-brass-400 text-xs font-bold flex items-center justify-center shrink-0 mt-0.5">
                    {idx + 1}
                  </span>
                  <div>
                    <h4 className="text-sm font-bold text-navy-900">{doc.docName}</h4>
                    <p className="text-xs text-slate-500">{doc.category}</p>
                  </div>
                </div>
                <div className="flex items-center gap-2 shrink-0">
                  <span className="text-xs font-semibold text-navy-700">+{doc.weight} pts</span>
                  <span
                    className={`text-[10px] font-bold uppercase tracking-wide px-2.5 py-0.5 rounded-full border ${
                      PRIORITY_BADGE[doc.priority] || PRIORITY_BADGE.MEDIUM
                    }`}
                  >
                    {doc.priority}
                  </span>
                </div>
              </div>

              <div className="sm:pl-8">
                <div className="rounded-lg bg-white border border-brass-200/80 px-3 py-2 text-xs sm:text-sm text-navy-900">
                  <span className="font-bold text-brass-700">Next step: </span>
                  {doc.nextStep}
                </div>
              </div>
            </li>
          ))}
        </ol>
      )}
    </div>
  );
}
