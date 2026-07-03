import { FormEvent, useEffect, useState } from 'react';
import { apiErrorMessage } from '../api/client';
import type { Correction, CorrectionPayload, OutfitAnalysis } from '../api/outfits';

type Props = {
  analysis: OutfitAnalysis;
  correction: Correction | null;
  onSave: (payload: CorrectionPayload) => Promise<void>;
};

export function CorrectionForm({ analysis, correction, onSave }: Props) {
  const [form, setForm] = useState<CorrectionPayload>(() => defaults(analysis, correction));
  const [status, setStatus] = useState<'idle' | 'saving' | 'saved'>('idle');
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setForm(defaults(analysis, correction));
  }, [analysis, correction]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setStatus('saving');
    setError(null);
    try {
      await onSave(form);
      setStatus('saved');
    } catch (caught) {
      setError(apiErrorMessage(caught, 'Could not save correction.'));
      setStatus('idle');
    }
  }

  function update(key: keyof CorrectionPayload, value: string) {
    setStatus('idle');
    setForm((current) => ({ ...current, [key]: value }));
  }

  return (
    <form className="panel form-panel" onSubmit={handleSubmit}>
      <div className="panel-heading">
        <p className="eyebrow">Correction</p>
        <h2>Refine the saved description</h2>
      </div>

      <div className="form-grid">
        <Field label="Top" value={form.corrected_top} onChange={(value) => update('corrected_top', value)} />
        <Field label="Bottom" value={form.corrected_bottom} onChange={(value) => update('corrected_bottom', value)} />
        <Field label="Shoes" value={form.corrected_shoes} onChange={(value) => update('corrected_shoes', value)} />
        <Field label="Outerwear" value={form.corrected_outerwear} onChange={(value) => update('corrected_outerwear', value)} />
        <Field label="Accessories" value={form.corrected_accessories} onChange={(value) => update('corrected_accessories', value)} />
        <Field label="Colors" value={form.corrected_colors} onChange={(value) => update('corrected_colors', value)} />
      </div>

      <label>
        Style summary
        <textarea value={form.corrected_style_summary} onChange={(event) => update('corrected_style_summary', event.target.value)} />
      </label>

      <label>
        Notes
        <textarea value={form.notes} onChange={(event) => update('notes', event.target.value)} />
      </label>

      {error && <p className="error-text">{error}</p>}
      <button type="submit" disabled={status === 'saving'}>
        {status === 'saving' ? 'Saving...' : status === 'saved' ? 'Saved' : 'Save correction'}
      </button>
    </form>
  );
}

function Field({ label, value, onChange }: { label: string; value: string; onChange: (value: string) => void }) {
  return (
    <label>
      {label}
      <input value={value} onChange={(event) => onChange(event.target.value)} />
    </label>
  );
}

function defaults(analysis: OutfitAnalysis, correction: Correction | null): CorrectionPayload {
  return {
    corrected_top: correction?.corrected_top ?? analysis.top_description,
    corrected_bottom: correction?.corrected_bottom ?? analysis.bottom_description,
    corrected_shoes: correction?.corrected_shoes ?? analysis.shoes_description,
    corrected_outerwear: correction?.corrected_outerwear ?? analysis.outerwear_description,
    corrected_accessories: correction?.corrected_accessories ?? analysis.accessories_description,
    corrected_colors: correction?.corrected_colors ?? analysis.colors,
    corrected_style_summary: correction?.corrected_style_summary ?? analysis.style_summary,
    notes: correction?.notes ?? '',
  };
}
