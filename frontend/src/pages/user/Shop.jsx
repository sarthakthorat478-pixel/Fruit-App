import { useEffect, useMemo, useState } from 'react';
import { Search, ShoppingCart, PackageX, Plus, Heart, Star } from 'lucide-react';
import { fruitApi, categoryApi, wishlistApi, errMessage } from '../../api/client';
import { useCart } from '../../context/CartContext';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import { currency } from '../../utils/format';

const FALLBACK_IMG =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="160"><rect width="100%" height="100%" fill="%23f1f5f9"/><text x="50%" y="50%" font-size="48" text-anchor="middle" dy=".35em">🍎</text></svg>';

export default function Shop() {
  const { add } = useCart();
  const { toast } = useToast();
  const [fruits, setFruits] = useState(null);
  const [categories, setCategories] = useState([]);
  const [activeCat, setActiveCat] = useState(null);
  const [search, setSearch] = useState('');

  useEffect(() => {
    Promise.all([fruitApi.list(), categoryApi.list()])
      .then(([f, c]) => { setFruits(f); setCategories(c); })
      .catch((err) => toast(errMessage(err), 'error'));
  }, [toast]);

  const filtered = useMemo(() => {
    if (!fruits) return [];
    return fruits.filter((f) => {
      const matchCat = activeCat == null || f.categoryId === activeCat;
      const matchSearch = f.name.toLowerCase().includes(search.toLowerCase());
      return matchCat && matchSearch;
    });
  }, [fruits, activeCat, search]);

  async function handleAdd(fruit) {
    try {
      await add(fruit.id, 1);
      toast(`${fruit.name} added to cart`);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  async function handleWishlist(fruit) {
    try {
      await wishlistApi.add(fruit.id);
      toast(`${fruit.name} added to wishlist`);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!fruits) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Shop Fresh Fruit</h1>
          <p className="page-subtitle">{filtered.length} product(s) available</p>
        </div>
        <div className="topbar-search" style={{ width: 260 }}>
          <Search size={17} />
          <input placeholder="Search fruit…" value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
      </div>

      <div className="flex gap-2 mb-4" style={{ flexWrap: 'wrap' }}>
        <button className={`chip-filter ${activeCat == null ? 'active' : ''}`} onClick={() => setActiveCat(null)}>All</button>
        {categories.map((c) => (
          <button key={c.id} className={`chip-filter ${activeCat === c.id ? 'active' : ''}`} onClick={() => setActiveCat(c.id)}>
            {c.name}
          </button>
        ))}
      </div>

      {filtered.length === 0 ? (
        <div className="card empty"><PackageX size={44} /><p>No fruit matches your search.</p></div>
      ) : (
        <div className="product-grid">
          {filtered.map((f) => {
            const out = !f.inStock;
            return (
              <div className="product-card" key={f.id}>
                <div className="product-img">
                  <img src={f.primaryImage || FALLBACK_IMG} alt={f.name} onError={(e) => (e.target.src = FALLBACK_IMG)} />
                  {f.categoryName && <span className="cat-tag">{f.categoryName}</span>}
                  <button className="wish-btn" onClick={() => handleWishlist(f)} title="Add to wishlist">
                    <Heart size={17} />
                  </button>
                </div>
                <div className="product-body">
                  <div className="flex justify-between items-center">
                    <span className="product-name">{f.name}</span>
                    {out ? <span className="badge badge-red">Out</span>
                      : Number(f.stockQuantity) <= 10 ? <span className="badge badge-amber">Low</span>
                      : <span className="badge badge-green">In stock</span>}
                  </div>
                  {f.avgRating > 0 && (
                    <div className="flex gap-2 items-center text-xs muted">
                      <Star size={13} fill="#f59e0b" color="#f59e0b" /> {f.avgRating} ({f.reviewCount})
                    </div>
                  )}
                  <p className="product-desc">{f.description}</p>
                  <span className="product-price">{currency(f.pricePerKg)} <small>/ kg</small></span>
                  <button className="btn btn-primary btn-block mt-2" disabled={out} onClick={() => handleAdd(f)}>
                    {out ? <PackageX size={16} /> : <Plus size={16} />}{out ? 'Unavailable' : 'Add to cart'}
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </>
  );
}
