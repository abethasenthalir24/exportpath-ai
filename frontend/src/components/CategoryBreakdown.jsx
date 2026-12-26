function barColor(pct) {
  if (pct >= 80) return 'bg-emerald-500';
  if (pct >= 50) return 'bg-brass-500';
  return 'bg-red-500';
}

export default function CategoryBreakdown({ categories }) {
  return (
    <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 sm:p-6">
      <div className="flex items-center justify-between gap-2 mb-4">
        <h3 className="text-base sm:text-lg font-bold text-navy-900">Category Breakdown</h3>
        <span className="text-xs font-medium text-slate-500">Weighted points</span>
      </div>

      <div className="space-y-4">
        {categories.map((cat) => (
          <div key={cat.category} className="space-y-1.5">
            <div className="flex items-center justify-between gap-3 text-sm">
              <span className="font-semibold text-navy-900">{cat.category}</span>
              <span className="text-xs font-semibold text-slate-600 whitespace-nowrap">
                {cat.earnedWeight}/{cat.totalWeight} pts ({cat.percentage}%)
              </span>
            </div>
            <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden">
              <div
                className={`h-full rounded-full transition-all duration-700 ease-out ${barColor(cat.percentage)}`}
                style={{ width: `${cat.percentage}%` }}
              />
            </div>
            <p className="text-xs text-slate-500">
              {cat.documentsHeld} of {cat.documentsTotal} documents held
            </p>
          </div>
        ))}
      </div>
    </div>
  );
}
