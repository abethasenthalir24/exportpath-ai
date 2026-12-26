import { useCallback, useEffect, useRef, useState } from 'react';
import { createAssessment, explainAssessment, fetchDemoPayload, fetchRules } from './api/client.js';
import AssessmentForm from './components/AssessmentForm.jsx';
import CategoryBreakdown from './components/CategoryBreakdown.jsx';
import Header from './components/Header.jsx';
import MissingDocuments from './components/MissingDocuments.jsx';
import ScoreCard from './components/ScoreCard.jsx';
import ScoreExplanation from './components/ScoreExplanation.jsx';

export default function App() {
  const [products, setProducts] = useState([]);
  const [targetCountries, setTargetCountries] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [disclaimer, setDisclaimer] = useState('');

  const [companyName, setCompanyName] = useState('');
  const [product, setProduct] = useState('');
  const [targetCountry, setTargetCountry] = useState('');
  const [documentsHeld, setDocumentsHeld] = useState([]);

  const [assessment, setAssessment] = useState(null);
  const [demoNote, setDemoNote] = useState('');
  const [explanation, setExplanation] = useState(null);
  const [explaining, setExplaining] = useState(false);
  const [explainError, setExplainError] = useState('');

  const [loadingRules, setLoadingRules] = useState(true);
  const [refreshingDocs, setRefreshingDocs] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [loadingDemo, setLoadingDemo] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [fieldErrors, setFieldErrors] = useState(null);

  const resultsRef = useRef(null);

  const loadInitialRules = useCallback(async () => {
    setLoadingRules(true);
    setErrorMessage('');
    try {
      const data = await fetchRules();
      setProducts(data.products || []);
      setTargetCountries(data.targetCountries || []);
      setDocuments(data.documents || []);
      setDisclaimer(data.dataDisclaimer || '');
      if (data.products?.length) {
        setProduct((prev) => prev || data.products[0]);
      }
      if (data.targetCountries?.length) {
        setTargetCountry((prev) => prev || data.targetCountries[0]);
      }
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setLoadingRules(false);
    }
  }, []);

  useEffect(() => {
    loadInitialRules();
  }, [loadInitialRules]);

  const refreshChecklist = useCallback(async (nextProduct, nextCountry) => {
    if (!nextProduct || !nextCountry) return;
    setRefreshingDocs(true);
    setErrorMessage('');
    try {
      const data = await fetchRules(nextProduct, nextCountry);
      setDocuments(data.documents || []);
      setDisclaimer(data.dataDisclaimer || '');
      const validCodes = new Set((data.documents || []).map((d) => d.docCode));
      setDocumentsHeld((prev) => prev.filter((code) => validCodes.has(code)));
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setRefreshingDocs(false);
    }
  }, []);

  const handleProductChange = (nextProduct) => {
    setProduct(nextProduct);
    setFieldErrors((prev) => (prev ? { ...prev, product: undefined } : null));
    refreshChecklist(nextProduct, targetCountry);
  };

  const handleTargetCountryChange = (nextCountry) => {
    setTargetCountry(nextCountry);
    setFieldErrors((prev) => (prev ? { ...prev, targetCountry: undefined } : null));
    refreshChecklist(product, nextCountry);
  };

  const handleCompanyNameChange = (value) => {
    setCompanyName(value);
    setFieldErrors((prev) => (prev ? { ...prev, companyName: undefined } : null));
  };

  const handleToggleDocument = (docCode) => {
    setDocumentsHeld((prev) =>
      prev.includes(docCode) ? prev.filter((code) => code !== docCode) : [...prev, docCode]
    );
  };

  const handleSelectAll = () => {
    setDocumentsHeld(documents.map((d) => d.docCode));
  };

  const handleClearAll = () => {
    setDocumentsHeld([]);
  };

  const scrollToResults = () => {
    requestAnimationFrame(() => {
      resultsRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });
  };

  const runAssessment = async (payload) => {
    setErrorMessage('');
    setFieldErrors(null);
    setExplanation(null);
    setExplainError('');
    const result = await createAssessment(payload);
    setAssessment(result);
    scrollToResults();
    return result;
  };

  const handleExplainScore = async () => {
    if (!assessment?.id) return;
    setExplaining(true);
    setExplainError('');
    try {
      const data = await explainAssessment(assessment.id);
      setExplanation(data);
    } catch (err) {
      setExplainError(err.message);
    } finally {
      setExplaining(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setDemoNote('');
    try {
      await runAssessment({
        companyName,
        product,
        targetCountry,
        documentsHeld
      });
    } catch (err) {
      setFieldErrors(err.fieldErrors || null);
      setErrorMessage(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const handleTryDemo = async () => {
    setLoadingDemo(true);
    setErrorMessage('');
    setFieldErrors(null);
    try {
      const demo = await fetchDemoPayload();
      const tailoredRules = await fetchRules(demo.product, demo.targetCountry);

      setDocuments(tailoredRules.documents || []);
      setDisclaimer(tailoredRules.dataDisclaimer || '');
      setCompanyName(demo.companyName);
      setProduct(demo.product);
      setTargetCountry(demo.targetCountry);
      setDocumentsHeld(demo.documentsHeld || []);
      setDemoNote(demo.note || '');

      await runAssessment({
        companyName: demo.companyName,
        product: demo.product,
        targetCountry: demo.targetCountry,
        documentsHeld: demo.documentsHeld || []
      });
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setLoadingDemo(false);
    }
  };

  return (
    <div className="min-h-screen flex flex-col">
      <Header disclaimer={disclaimer} />

      <main className="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 py-6 sm:py-8 space-y-6">
        {errorMessage && (
          <div
            role="alert"
            className="rounded-xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-800 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2"
          >
            <div>
              <span className="font-bold">Error: </span>
              {errorMessage}
            </div>
            {products.length === 0 && (
              <button
                type="button"
                onClick={loadInitialRules}
                className="self-start sm:self-center rounded-lg bg-red-700 hover:bg-red-800 text-white text-xs font-semibold px-3 py-1.5"
              >
                Retry
              </button>
            )}
          </div>
        )}

        <AssessmentForm
          products={products}
          targetCountries={targetCountries}
          documents={documents}
          companyName={companyName}
          product={product}
          targetCountry={targetCountry}
          documentsHeld={documentsHeld}
          fieldErrors={fieldErrors}
          loadingRules={loadingRules}
          refreshingDocs={refreshingDocs}
          submitting={submitting}
          loadingDemo={loadingDemo}
          onCompanyNameChange={handleCompanyNameChange}
          onProductChange={handleProductChange}
          onTargetCountryChange={handleTargetCountryChange}
          onToggleDocument={handleToggleDocument}
          onSelectAll={handleSelectAll}
          onClearAll={handleClearAll}
          onTryDemo={handleTryDemo}
          onSubmit={handleSubmit}
        />

        {assessment && (
          <section ref={resultsRef} className="space-y-6 pt-2 scroll-mt-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-lg sm:text-xl font-extrabold text-navy-900">
                2. Export Readiness Report
              </h2>
              {demoNote && (
                <span className="inline-flex items-center rounded-full bg-brass-100 border border-brass-200 px-3 py-1 text-xs font-medium text-navy-800">
                  Demo loaded: {demoNote}
                </span>
              )}
            </div>

            <ScoreCard assessment={assessment} />

            <ScoreExplanation
              explanation={explanation}
              loading={explaining}
              error={explainError}
              onExplain={handleExplainScore}
            />

            <div className="grid grid-cols-1 lg:grid-cols-5 gap-6 items-start">
              <div className="lg:col-span-2">
                <CategoryBreakdown categories={assessment.categoryBreakdown} />
              </div>
              <div className="lg:col-span-3">
                <MissingDocuments missingDocuments={assessment.missingDocuments} />
              </div>
            </div>

            <p className="text-xs text-slate-500 text-center">
              {assessment.dataDisclaimer}
            </p>
          </section>
        )}
      </main>

      <footer className="bg-white border-t border-slate-200 mt-10">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 py-4 flex flex-col sm:flex-row items-center justify-between gap-2 text-xs text-slate-500">
          <div className="flex flex-wrap items-center justify-center sm:justify-start gap-x-2 gap-y-1">
            <span>
              Built by <strong className="text-navy-900">Abetha Senthalir</strong>
            </span>
            <span className="text-slate-300" aria-hidden="true">·</span>
            <a
              href="https://github.com/abethasenthalir24"
              target="_blank"
              rel="noreferrer"
              className="font-medium text-navy-700 hover:text-brass-700 underline underline-offset-2 transition-colors"
            >
              GitHub
            </a>
            <span className="text-slate-300" aria-hidden="true">·</span>
            <a
              href="https://linkedin.com/in/abethasenthalir"
              target="_blank"
              rel="noreferrer"
              className="font-medium text-navy-700 hover:text-brass-700 underline underline-offset-2 transition-colors"
            >
              LinkedIn
            </a>
          </div>
          <span>All compliance rules and weights shown are demo data.</span>
        </div>
      </footer>
    </div>
  );
}
