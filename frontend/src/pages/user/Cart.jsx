import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Minus, Plus, Trash2, ShoppingBag, ShoppingCart, Tag, BookmarkPlus, MapPin } from 'lucide-react';
import { useCart } from '../../context/CartContext';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { addressApi, couponApi, orderApi, paymentApi, errMessage } from '../../api/client';
import Modal from '../../components/Modal';
import { currency, qty as fmtQty } from '../../utils/format';

const FALLBACK_IMG =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="60" height="60"><rect width="100%" height="100%" fill="%23f1f5f9"/><text x="50%" y="50%" font-size="28" text-anchor="middle" dy=".35em">🍎</text></svg>';

export default function Cart() {
  const { cart, update, remove, clear, saveForLater, refresh } = useCart();
  const { user } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();

  const [couponCode, setCouponCode] = useState('');
  const [coupon, setCoupon] = useState(null); // { discount }
  const [checkout, setCheckout] = useState(false);
  const [addresses, setAddresses] = useState([]);
  const [addressId, setAddressId] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState('COD');
  const [placing, setPlacing] = useState(false);

  useEffect(() => {
    if (checkout) {
      addressApi.list().then((list) => {
        setAddresses(list);
        const def = list.find((a) => a.defaultAddress) || list[0];
        if (def) setAddressId(def.id);
      }).catch((err) => toast(errMessage(err), 'error'));
    }
  }, [checkout, toast]);

  async function changeQty(item, delta) {
    const next = Math.max(0, Number(item.quantityKg) + delta);
    try {
      await update(item.fruitId, next);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  async function applyCoupon() {
    if (!couponCode.trim()) return;
    try {
      const res = await couponApi.validate(couponCode.trim(), cart.subtotal);
      if (res.valid) {
        setCoupon({ code: res.code, discount: Number(res.discount) });
        toast(res.message);
      } else {
        setCoupon(null);
        toast(res.message, 'error');
      }
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  async function finishOrder(order) {
    await refresh();
    setCheckout(false);
    toast(`Order ${order.orderNumber} placed!`);
    navigate('/app/orders');
  }

  // Opens the hosted Razorpay modal; verifies the signature server-side on success.
  function openRazorpay(order, rp) {
    return new Promise((resolve) => {
      if (!window.Razorpay) {
        toast('Could not load the payment gateway. Please try again.', 'error');
        setPlacing(false);
        resolve();
        return;
      }
      const options = {
        key: rp.keyId,
        amount: Math.round(Number(rp.amount) * 100),
        currency: rp.currency || 'INR',
        name: 'FreshCart',
        description: `Order ${order.orderNumber}`,
        order_id: rp.razorpayOrderId,
        prefill: { name: user?.fullName || '', email: user?.email || '' },
        theme: { color: '#22c55e' },
        handler: async (response) => {
          try {
            await paymentApi.verify({
              orderId: order.id,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            });
            toast('Payment successful ✅');
            await finishOrder(order);
          } catch (err) {
            toast(errMessage(err, 'Payment verification failed'), 'error');
          } finally {
            setPlacing(false);
            resolve();
          }
        },
        modal: {
          ondismiss: () => {
            toast('Payment cancelled. Your order is awaiting payment.', 'info');
            setPlacing(false);
            resolve();
          },
        },
      };
      const rzp = new window.Razorpay(options);
      rzp.on('payment.failed', (resp) => {
        toast(resp?.error?.description || 'Payment failed', 'error');
      });
      rzp.open();
    });
  }

  async function placeOrder() {
    if (!addressId) {
      toast('Please select a delivery address', 'error');
      return;
    }
    setPlacing(true);
    try {
      const order = await orderApi.place({
        addressId,
        paymentMethod,
        couponCode: coupon ? coupon.code : null,
      });
      if (paymentMethod === 'RAZORPAY') {
        const rp = await paymentApi.razorpay(order.id);
        if (!rp.mock) {
          // Real Razorpay: the modal handles verification + navigation.
          await openRazorpay(order, rp);
          return;
        }
        // Mock fallback (no real keys configured).
        await paymentApi.verify({
          orderId: order.id,
          razorpayOrderId: rp.razorpayOrderId,
          razorpayPaymentId: 'pay_mock_' + Date.now(),
          razorpaySignature: 'mock_sig',
        });
        toast('Payment successful (mock) ✅');
      }
      await finishOrder(order);
      setPlacing(false);
    } catch (err) {
      toast(errMessage(err), 'error');
      setPlacing(false);
    }
  }

  const empty = cart.items.length === 0;
  const discount = coupon ? coupon.discount : 0;
  const afterDiscount = Math.max(0, cart.subtotal - discount);
  const deliveryFee = afterDiscount >= 500 ? 0 : afterDiscount > 0 ? 40 : 0;
  const total = afterDiscount + deliveryFee;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">My Cart</h1>
          <p className="page-subtitle">{cart.itemCount} item(s) in your cart</p>
        </div>
        {!empty && (
          <button className="btn btn-secondary" onClick={() => clear().then(() => { setCoupon(null); toast('Cart cleared', 'info'); })}>
            <Trash2 size={16} /> Clear cart
          </button>
        )}
      </div>

      {empty && cart.savedForLater.length === 0 ? (
        <div className="card empty">
          <ShoppingCart size={48} />
          <p>Your cart is empty.</p>
          <button className="btn btn-primary mt-4" onClick={() => navigate('/app/shop')}>Browse fruit</button>
        </div>
      ) : (
        <div className="grid two-col">
          <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
            {!empty && (
              <div className="card">
                <div className="table-wrap">
                  <table className="data">
                    <thead><tr><th>Product</th><th>Price</th><th>Qty</th><th>Subtotal</th><th></th></tr></thead>
                    <tbody>
                      {cart.items.map((item) => (
                        <tr key={item.id}>
                          <td>
                            <div className="flex gap-3 items-center">
                              <img className="thumb" src={item.imageUrl || FALLBACK_IMG} alt={item.name} onError={(e) => (e.target.src = FALLBACK_IMG)} />
                              <div className="font-bold">{item.name}</div>
                            </div>
                          </td>
                          <td>{currency(item.pricePerKg)}<span className="muted text-xs">/kg</span></td>
                          <td>
                            <div className="stepper">
                              <button onClick={() => changeQty(item, -0.5)}><Minus size={15} /></button>
                              <span>{fmtQty(item.quantityKg)}</span>
                              <button onClick={() => changeQty(item, 0.5)}><Plus size={15} /></button>
                            </div>
                          </td>
                          <td className="font-bold">{currency(item.lineTotal)}</td>
                          <td>
                            <div className="flex gap-2">
                              <button className="btn-icon" title="Save for later" onClick={() => saveForLater(item.fruitId, true)}>
                                <BookmarkPlus size={17} />
                              </button>
                              <button className="btn-icon" title="Remove" onClick={() => remove(item.fruitId)}>
                                <Trash2 size={17} color="var(--red)" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {cart.savedForLater.length > 0 && (
              <div className="card">
                <div className="card-header"><div className="card-title">Saved for later</div></div>
                <div className="table-wrap">
                  <table className="data">
                    <tbody>
                      {cart.savedForLater.map((item) => (
                        <tr key={item.id}>
                          <td>
                            <div className="flex gap-3 items-center">
                              <img className="thumb" src={item.imageUrl || FALLBACK_IMG} alt={item.name} onError={(e) => (e.target.src = FALLBACK_IMG)} />
                              <div className="font-bold">{item.name}</div>
                            </div>
                          </td>
                          <td>{currency(item.pricePerKg)}/kg</td>
                          <td>
                            <button className="btn btn-secondary btn-sm" onClick={() => saveForLater(item.fruitId, false)}>Move to cart</button>
                          </td>
                          <td>
                            <button className="btn-icon" onClick={() => remove(item.fruitId)}><Trash2 size={17} color="var(--red)" /></button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </div>

          {!empty && (
            <div className="card card-pad" style={{ height: 'fit-content' }}>
              <h3 className="card-title mb-4">Order Summary</h3>

              <div className="flex gap-2 mb-4">
                <input className="input" placeholder="Coupon code" value={couponCode} onChange={(e) => setCouponCode(e.target.value)} />
                <button className="btn btn-secondary" onClick={applyCoupon}><Tag size={15} /> Apply</button>
              </div>

              <div className="flex justify-between mb-4"><span className="muted">Subtotal</span><span className="font-bold">{currency(cart.subtotal)}</span></div>
              {discount > 0 && (
                <div className="flex justify-between mb-4"><span className="muted">Discount ({coupon.code})</span><span className="font-bold" style={{ color: 'var(--primary)' }}>−{currency(discount)}</span></div>
              )}
              <div className="flex justify-between mb-4">
                <span className="muted">Delivery</span>
                {deliveryFee === 0 ? <span className="badge badge-green">Free</span> : <span className="font-bold">{currency(deliveryFee)}</span>}
              </div>
              <div style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }} className="flex justify-between">
                <span className="font-bold" style={{ fontSize: 16 }}>Total</span>
                <span className="font-bold" style={{ fontSize: 22, color: 'var(--primary-dark)' }}>{currency(total)}</span>
              </div>
              <button className="btn btn-primary btn-block mt-4" onClick={() => setCheckout(true)}><ShoppingBag size={17} /> Checkout</button>
            </div>
          )}
        </div>
      )}

      {checkout && (
        <Modal
          title="Checkout"
          onClose={() => setCheckout(false)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setCheckout(false)}>Cancel</button>
              <button className="btn btn-primary" disabled={placing} onClick={placeOrder}>
                {placing ? 'Placing…' : `Place order · ${currency(total)}`}
              </button>
            </>
          }
        >
          <div className="field">
            <label>Delivery address</label>
            {addresses.length === 0 ? (
              <div className="demo-box">
                No saved addresses. <span className="link" style={{ cursor: 'pointer' }} onClick={() => { setCheckout(false); navigate('/app/addresses'); }}>Add one →</span>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                {addresses.map((a) => (
                  <label key={a.id} className={`addr-option ${addressId === a.id ? 'selected' : ''}`}>
                    <input type="radio" name="addr" checked={addressId === a.id} onChange={() => setAddressId(a.id)} />
                    <div>
                      <div className="font-bold text-sm"><MapPin size={13} /> {a.fullName} {a.defaultAddress && <span className="badge badge-green">Default</span>}</div>
                      <div className="text-xs muted">{a.line1}, {a.city}, {a.state} {a.pincode} · {a.mobile}</div>
                    </div>
                  </label>
                ))}
              </div>
            )}
          </div>

          <div className="field">
            <label>Payment method</label>
            <div className="flex gap-2">
              <button type="button" className={`chip-filter ${paymentMethod === 'COD' ? 'active' : ''}`} onClick={() => setPaymentMethod('COD')}>Cash on Delivery</button>
              <button type="button" className={`chip-filter ${paymentMethod === 'RAZORPAY' ? 'active' : ''}`} onClick={() => setPaymentMethod('RAZORPAY')}>Pay Online (Razorpay)</button>
            </div>
          </div>

          <div className="demo-box" style={{ marginTop: 8 }}>
            Paying <b>{currency(total)}</b> for <b>{cart.itemCount} item(s)</b>{discount > 0 && <> (incl. {currency(discount)} off)</>}.
          </div>
        </Modal>
      )}
    </>
  );
}
