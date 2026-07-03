import { Link } from 'react-router-dom';
import type { ImageHistoryItem } from '../api/outfits';

type Props = {
  item: ImageHistoryItem;
};

export function HistoryCard({ item }: Props) {
  return (
    <Link className="history-card" to={`/images/${item.id}`}>
      <img src={item.thumbnail_url} alt="" />
      <div>
        <time dateTime={item.uploaded_at}>{new Date(item.uploaded_at).toLocaleString()}</time>
        <p>{item.style_summary}</p>
      </div>
    </Link>
  );
}
