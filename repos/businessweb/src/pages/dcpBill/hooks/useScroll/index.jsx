import { useEffect, useState } from 'react';

let scheduledAnimationFrame = false;

function useScroll() {
  const [scrollYNow, setScrollYNow] = useState(-1);
  const [isPull, setIsPull] = useState(false);

  useEffect(() => {
    const onPageScroll = () => {
      if (scheduledAnimationFrame) return;
      scheduledAnimationFrame = true;
      const scrollY =
        document.documentElement.scrollTop ||
        window.pageYOffset ||
        document.body.scrollTop;
      setIsPull(scrollY > scrollYNow);
      setScrollYNow(scrollY);

      window.requestAnimationFrame(() => {
        scheduledAnimationFrame = false;
      });
    };

    window.addEventListener('scroll', onPageScroll, false);
    return () => window.removeEventListener('scroll', onPageScroll, false);
  }, []);

  return { scrollY: scrollYNow, isPull };
}

export default useScroll;
