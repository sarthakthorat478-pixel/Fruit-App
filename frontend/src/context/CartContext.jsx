import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { cartApi } from '../api/client';
import { useAuth } from './AuthContext';

const EMPTY = { items: [], savedForLater: [], subtotal: 0, itemCount: 0 };

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { user, isAdmin } = useAuth();
  const [cart, setCart] = useState(EMPTY);

  const refresh = useCallback(async () => {
    if (!user || isAdmin) {
      setCart(EMPTY);
      return;
    }
    try {
      setCart(await cartApi.get());
    } catch {
      /* ignore */
    }
  }, [user, isAdmin]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  async function add(fruitId, quantityKg = 1) {
    const data = await cartApi.add(fruitId, quantityKg);
    setCart(data);
    return data;
  }
  async function update(fruitId, quantityKg) {
    setCart(await cartApi.update(fruitId, quantityKg));
  }
  async function saveForLater(fruitId, saved) {
    setCart(await cartApi.saveForLater(fruitId, saved));
  }
  async function remove(fruitId) {
    setCart(await cartApi.remove(fruitId));
  }
  async function clear() {
    await cartApi.clear();
    await refresh();
  }

  return (
    <CartContext.Provider value={{ cart, refresh, add, update, saveForLater, remove, clear }}>
      {children}
    </CartContext.Provider>
  );
}

export const useCart = () => useContext(CartContext);
