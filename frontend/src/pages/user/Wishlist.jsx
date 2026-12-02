import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Heart, Trash2, Plus, PackageX } from 'lucide-react';
import { wishlistApi, errMessage } from '../../api/client';
import { useCart } from '../../context/CartContext';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import { currency } from '../../utils/format';

const FALLBACK_IMG =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="160"><rect width="100%" height="100%" fill="%23f1f5f9"/><text x="50%" y="50%" font-size="48" text-anchor="middle" dy=".35em">🍎</text></svg>';

export default function Wishlist() {
  const { add } = useCart();
  const { toast } = useToast();
  const [items, setItems] = useState(null);

  useEffect(() => {
    wishlistApi.list().then(setItems).catch((err) => toast(errMessage(err), 'error'));
  }, [toast]);

  async function remove(fruitId) {
    setItems(await wishlistApi.remove(fruitId));
  }

  async function moveToCart(item) {
    try {
      await add(item.fruitId, 1);
      setItems(await wishlistApi.remove(item.fruitId));
      toast(`${item.name} moved to cart`);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!items) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">My Wishlist</h1>
          <p className="page-subtitle">{items.length} saved item(s)</p>
        </div>
      </div>

      {items.length === 0 ? (
        <div className="card empty">
          <Heart size={48} />
          <p>Your wishlist is empty.</p>
          <Link to="/app/shop" className="btn btn-primary mt-4">Browse fruit</Link>
        </div>
      ) : (
        <div className="product-grid">
          {items.map((item) => {
            const out = Number(item.stockQuantity) <= 0;
            return (
              <div className="product-card" key={item.id}>
                <div className="product-img">
                  <img src={item.imageUrl || FALLBACK_IMG} alt={item.name} onError={(e) => (e.target.src = FALLBACK_IMG)} />
                </div>
                <div className="product-body">
                  <span className="product-name">{item.name}</span>
                  <span className="product-price">{currency(item.pricePerKg)} <small>/ kg</small></span>
                  <div className="flex gap-2 mt-2">
                    <button className="btn btn-primary btn-sm" style={{ flex: 1 }} disabled={out} onClick={() => moveToCart(item)}>
                      <Plus size={15} /> {out ? 'Out of stock' : 'Add to cart'}
                    </button>
                    <button className="btn-icon" onClick={() => remove(item.fruitId)} title="Remove">
                      <Trash2 size={17} color="var(--red)" />
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </>
  );
}
