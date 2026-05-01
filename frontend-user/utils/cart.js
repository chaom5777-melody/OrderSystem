const CART_STORAGE_KEY = 'cart';

const getCart = () => wx.getStorageSync(CART_STORAGE_KEY) || [];

const setCart = (cart = []) => {
  wx.setStorageSync(CART_STORAGE_KEY, cart);
  return cart;
};

const getCartSummary = (cart = getCart()) => ({
  cart,
  cartTotal: cart.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0).toFixed(2),
  cartCount: cart.reduce((sum, item) => sum + Number(item.quantity || 0), 0),
});

const addCartItem = ({ id, productId, name, price, quantity = 1 }) => {
  const cart = getCart();
  const index = cart.findIndex((item) => item.id === id);

  if (index >= 0) {
    cart[index].quantity += quantity;
  } else {
    cart.push({
      id,
      productId: productId || id,
      name,
      price,
      quantity,
    });
  }

  return setCart(cart);
};

const updateCartItemQuantity = (id, nextQuantity) => {
  const cart = getCart();
  const index = cart.findIndex((item) => item.id === id);

  if (index < 0) {
    return cart;
  }

  if (nextQuantity <= 0) {
    cart.splice(index, 1);
  } else {
    cart[index].quantity = nextQuantity;
  }

  return setCart(cart);
};

const removeCartItem = (id) => setCart(getCart().filter((item) => item.id !== id));

const clearCart = () => setCart([]);

module.exports = {
  addCartItem,
  clearCart,
  getCart,
  getCartSummary,
  removeCartItem,
  setCart,
  updateCartItemQuantity,
};
