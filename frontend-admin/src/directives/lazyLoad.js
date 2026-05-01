export default {
  mounted(el, binding) {
    if ('IntersectionObserver' in window) {
      const observer = new IntersectionObserver(
        (entries) => {
          entries.forEach((entry) => {
            if (entry.isIntersecting) {
              const img = entry.target;
              const src = img.getAttribute('data-src');
              if (src) {
                img.src = src;
                img.removeAttribute('data-src');
              }
              observer.unobserve(img);
            }
          });
        },
        {
          rootMargin: '50px 0px',
          threshold: 0.01
        }
      );
      el._lazyObserver = observer;
      el._lazySrc = binding.value;
      el.setAttribute('data-src', binding.value);
      observer.observe(el);
    } else {
      el.src = binding.value;
    }
  },
  updated(el, binding) {
    if (el._lazyObserver) {
      el._lazyObserver.unobserve(el);
    }
    el.setAttribute('data-src', binding.value);
    el._lazySrc = binding.value;
    if (el._lazyObserver) {
      el._lazyObserver.observe(el);
    }
  },
  unmounted(el) {
    if (el._lazyObserver) {
      el._lazyObserver.disconnect();
      delete el._lazyObserver;
    }
  }
};