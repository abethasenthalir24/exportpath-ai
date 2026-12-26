export default function ScoreExplanation({
  explanation,
  loading,
  error,
  onExplain
}) {
  return (
    <div className="bg-white rounded-2xl border-2 border-navy-900/15 shadow-sm overflow-hidden">
      <div className="px-5 sm:px-6 py-4 bg-brass-50 border-b border-brass-200 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h3 className="text-base font-bold text-navy-900">Plain-English Score Advisor</h3>
          <p className="text-xs text-navy-700/80 mt-0.5">
            Calls Gemini AI on the backend, with an automatic rule-based fallback if unavailable.
          </p>
        </div>

        <button
          type="button"
          onClick={onExplain}
          disabled={loading}
          className="inline-flex items-center justify-center gap-2 rounded-lg bg-navy-900 hover:bg-navy-800 active:bg-navy-950 disabled:opacity-60 disabled:cursor-not-allowed text-brass-400 font-semibold text-sm px-4 py-2.5 transition-colors shadow-sm shrink-0"
        >
          {loading ? (
            <>
              <span className="w-4 h-4 border-2 border-brass-400/30 border-t-brass-400 rounded-full animate-spin" />
              Explaining…
            </>
          ) : (
            <>
              <svg
                className="w-4 h-4"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M12 3l1.9 5.8L20 11l-6.1 2.2L12 19l-1.9-5.8L4 11l6.1-2.2L12 3z" />
              </svg>
              {explanation ? 'Explain again' : 'Explain my score'}
            </>
          )}
        </button>
      </div>

      <div className="p-5 sm:p-6">
        {error && (
          <div
            role="alert"
            className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-800 mb-3"
          >
            <span className="font-bold">Could not load explanation: </span>
            {error}
          </div>
        )}

        {!explanation && !loading && !error && (
          <p className="text-sm text-slate-600">
            Click <strong className="text-navy-900">Explain my score</strong> to get a concise summary of your strongest area, biggest gap, and top 3 actions to prioritize first.
          </p>
        )}

        {loading && !explanation && (
          <div className="flex items-center gap-3 text-sm text-navy-700 py-2">
            <span className="w-4 h-4 border-2 border-navy-200 border-t-navy-800 rounded-full animate-spin" />
            Generating a tailored explanation for your assessment…
          </div>
        )}

        {explanation && (
          <div className="space-y-3">
            <div className="flex flex-wrap items-center gap-2">
              {explanation.source === 'ai' ? (
                <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 border border-emerald-200 px-2.5 py-0.5 text-xs font-semibold text-emerald-800">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-500" />
                  Gemini AI · {explanation.model}
                </span>
              ) : (
                <span className="inline-flex items-center gap-1.5 rounded-full bg-brass-100 border border-brass-200 px-2.5 py-0.5 text-xs font-semibold text-navy-900">
                  <span className="w-1.5 h-1.5 rounded-full bg-brass-600" />
                  Rule-based Fallback
                </span>
              )}

              {explanation.fallbackReason && (
                <span className="text-xs text-slate-500">{explanation.fallbackReason}</span>
              )}
            </div>

            <div className="rounded-xl bg-slate-50 border border-slate-200 p-4 text-sm text-navy-900 leading-relaxed whitespace-pre-line">
              {explanation.explanation}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
