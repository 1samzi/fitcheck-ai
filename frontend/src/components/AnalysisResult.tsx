import type { OutfitAnalysis } from '../api/outfits';

const fields = [
  ['Top', 'top_description'],
  ['Bottom', 'bottom_description'],
  ['Shoes', 'shoes_description'],
  ['Outerwear', 'outerwear_description'],
  ['Accessories', 'accessories_description'],
  ['Colors', 'colors'],
] as const;

type Props = {
  analysis: OutfitAnalysis;
};

export function AnalysisResult({ analysis }: Props) {
  return (
    <section className="panel">
      <div className="panel-heading">
        <p className="eyebrow">AI description</p>
        <h2>{analysis.style_summary}</h2>
      </div>

      <dl className="detail-grid">
        {fields.map(([label, key]) => (
          <div key={key}>
            <dt>{label}</dt>
            <dd>{analysis[key]}</dd>
          </div>
        ))}
      </dl>

      <div className="notes">
        <h3>Confidence notes</h3>
        <p>{analysis.confidence_notes}</p>
      </div>
    </section>
  );
}
