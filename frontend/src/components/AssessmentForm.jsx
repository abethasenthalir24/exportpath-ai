const PRIORITY_STYLES = {
  CRITICAL: 'bg-red-50 text-red-700 border-red-200',
  HIGH: 'bg-amber-50 text-amber-800 border-amber-200',
  MEDIUM: 'bg-navy-50 text-navy-700 border-navy-100',
  LOW: 'bg-slate-100 text-slate-600 border-slate-200'
};

function groupByCategory(documents) {
  const groups = new Map();
  for (const doc of documents) {
    if (!groups.has(doc.category)) {
      groups.set(doc.category, []);
    }
    groups.get(doc.category).push(doc);
  }
  return Array.from(groups.entries());
}

export default function AssessmentForm({
  products,
  targetCountries,
  documents,
  companyName,
  product,
  targetCountry,
  documentsHeld,
  fieldErrors,
  loadingRules,
  refreshingDocs,
  submitting,
  loadingDemo,
  onCompanyNameChange,
  onProductChange,
  onTargetCountryChange,
  onToggleDocument,
  onSelectAll,
  onClearAll,
  onTryDemo,
  onSubmit
}) {
  const groupedDocs = groupByCategory(documents);
  const busy = submitting || loadingDemo;

  return (
    <form
      onSubmit={onSubmit}
      className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden"
      noValidate
    >
      <div className="px-5 sm:px-6 py-4 bg-navy-900 text-white flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h2 className="text-base sm:text-lg font-bold">1. Check Your Readiness</h2>
          <p className="text-xs text-navy-100/75 mt-0.5">
            Enter your business details and select the export documents you currently hold.
          </p>
        </div>

        <button
          type="button"
          onClick={onTryDemo}
          disabled={busy || loadingRules}
          className="inline-flex items-center justify-center gap-2 rounded-lg bg-brass-500 hover:bg-brass-400 active:bg-brass-600 disabled:opacity-60 disabled:cursor-not-allowed text-navy-950 font-semibold text-sm px-4 py-2 transition-colors shadow-sm shrink-0"
        >
          {loadingDemo ? (
            <>
              <span className="w-3.5 h-3.5 border-2 border-navy-950/30 border-t-navy-950 rounded-full animate-spin" />
              Loading demo…
            </>
          ) : (
            <>Try Demo (Kovai Cotton Works)</>
          )}
        </button>
      </div>

      <div className="p-5 sm:p-6 space-y-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label htmlFor="companyName" className="block text-sm font-semibold text-navy-900 mb-1.5">
              Company Name
            </label>
            <input
              id="companyName"
              type="text"
              value={companyName}
              onChange={(e) => onCompanyNameChange(e.target.value)}
              placeholder="e.g., Kovai Cotton Works"
              className={`w-full rounded-lg border px-3.5 py-2.5 text-sm text-navy-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-brass-500/40 focus:border-brass-500 transition ${
                fieldErrors?.companyName ? 'border-red-400 bg-red-50/40' : 'border-slate-300'
              }`}
              required
            />
            {fieldErrors?.companyName && (
              <p className="mt-1 text-xs text-red-600">{fieldErrors.companyName}</p>
            )}
          </div>

          <div>
            <label htmlFor="product" className="block text-sm font-semibold text-navy-900 mb-1.5">
              Product Category
            </label>
            <select
              id="product"
              value={product}
              onChange={(e) => onProductChange(e.target.value)}
              disabled={loadingRules}
              className={`w-full rounded-lg border px-3.5 py-2.5 text-sm text-navy-900 bg-white focus:outline-none focus:ring-2 focus:ring-brass-500/40 focus:border-brass-500 transition ${
                fieldErrors?.product ? 'border-red-400 bg-red-50/40' : 'border-slate-300'
              }`}
            >
              {products.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
            {fieldErrors?.product && (
              <p className="mt-1 text-xs text-red-600">{fieldErrors.product}</p>
            )}
          </div>

          <div>
            <label htmlFor="targetCountry" className="block text-sm font-semibold text-navy-900 mb-1.5">
              Target Country
            </label>
            <select
              id="targetCountry"
              value={targetCountry}
              onChange={(e) => onTargetCountryChange(e.target.value)}
              disabled={loadingRules}
              className={`w-full rounded-lg border px-3.5 py-2.5 text-sm text-navy-900 bg-white focus:outline-none focus:ring-2 focus:ring-brass-500/40 focus:border-brass-500 transition ${
                fieldErrors?.targetCountry ? 'border-red-400 bg-red-50/40' : 'border-slate-300'
              }`}
            >
              {targetCountries.map((country) => (
                <option key={country} value={country}>
                  {country}
                </option>
              ))}
            </select>
            {fieldErrors?.targetCountry && (
              <p className="mt-1 text-xs text-red-600">{fieldErrors.targetCountry}</p>
            )}
          </div>
        </div>

        <div className="space-y-4">
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 pb-2 border-b border-slate-200">
            <div className="flex items-center gap-2">
              <h3 className="text-sm font-bold text-navy-900">
                Documents Currently Held ({documentsHeld.length}/{documents.length})
              </h3>
              {refreshingDocs && (
                <span className="inline-flex items-center gap-1.5 text-xs text-navy-600">
                  <span className="w-3 h-3 border-2 border-navy-200 border-t-navy-600 rounded-full animate-spin" />
                  Updating rules…
                </span>
              )}
            </div>

            <div className="flex items-center gap-3 text-xs font-semibold">
              <button
                type="button"
                onClick={onSelectAll}
                className="text-navy-700 hover:text-brass-700 underline underline-offset-2"
              >
                Select all
              </button>
              <span className="text-slate-300">|</span>
              <button
                type="button"
                onClick={onClearAll}
                className="text-slate-500 hover:text-navy-900 underline underline-offset-2"
              >
                Clear all
              </button>
            </div>
          </div>

          {loadingRules ? (
            <div className="py-10 flex items-center justify-center gap-3 text-sm text-slate-500">
              <span className="w-5 h-5 border-2 border-navy-200 border-t-navy-700 rounded-full animate-spin" />
              Loading demo compliance checklist…
            </div>
          ) : (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
              {groupedDocs.map(([category, docs]) => (
                <div
                  key={category}
                  className="rounded-xl border border-slate-200 bg-slate-50/60 p-4 space-y-2.5"
                >
                  <h4 className="text-xs font-bold uppercase tracking-wider text-navy-700">
                    {category}
                  </h4>
                  <div className="space-y-2">
                    {docs.map((doc) => {
                      const checked = documentsHeld.includes(doc.docCode);
                      const priorityClass =
                        PRIORITY_STYLES[doc.priority] || PRIORITY_STYLES.MEDIUM;
                      return (
                        <label
                          key={doc.docCode}
                          className={`flex items-start gap-3 p-2.5 rounded-lg border cursor-pointer transition-colors ${
                            checked
                              ? 'bg-brass-50 border-brass-400/70'
                              : 'bg-white border-slate-200 hover:border-navy-600/30'
                          }`}
                        >
                          <input
                            type="checkbox"
                            checked={checked}
                            onChange={() => onToggleDocument(doc.docCode)}
                            className="mt-0.5 h-4 w-4 rounded border-slate-300 text-navy-900 focus:ring-brass-500 accent-navy-900 shrink-0"
                          />
                          <div className="min-w-0 flex-1">
                            <div className="flex flex-wrap items-center justify-between gap-2">
                              <span className="text-sm font-semibold text-navy-900">
                                {doc.docName}
                              </span>
                              <span
                                className={`text-[10px] font-bold uppercase tracking-wide px-2 py-0.5 rounded-full border ${priorityClass}`}
                              >
                                {doc.priority} · {doc.weight} pts
                              </span>
                            </div>
                            <p className="text-xs text-slate-600 mt-0.5 leading-relaxed">
                              {doc.description}
                            </p>
                          </div>
                        </label>
                      );
                    })}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="pt-2 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
          <p className="text-xs text-slate-500">
            Compliance checklist tailored for{' '}
            <span className="font-semibold text-navy-800">{product || 'selected product'}</span> →{' '}
            <span className="font-semibold text-navy-800">
              {targetCountry || 'selected country'}
            </span>{' '}
            (demo data).
          </p>

          <button
            type="submit"
            disabled={busy || loadingRules}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-navy-900 hover:bg-navy-800 active:bg-navy-950 disabled:opacity-60 disabled:cursor-not-allowed text-white font-semibold text-sm px-6 py-3 transition-colors shadow-sm"
          >
            {submitting ? (
              <>
                <span className="w-4 h-4 border-2 border-white/30 border-t-brass-400 rounded-full animate-spin" />
                Calculating Score…
              </>
            ) : (
              'Calculate Export Readiness'
            )}
          </button>
        </div>
      </div>
    </form>
  );
}
