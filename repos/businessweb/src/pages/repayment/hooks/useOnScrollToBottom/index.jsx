import { useEffect, useRef } from 'react';

const useOnScrollToBottom = (callback, threshold = 50) => {
  const isTrigger = useRef(false);

  useEffect(() => {
    const handleScroll = () => {
      const scrollY = window.scrollY || document.documentElement.scrollTop;
      const { scrollHeight, clientHeight } = document.body;
      if (
        !isTrigger.current &&
        scrollHeight - scrollY - clientHeight < threshold
      ) {
        isTrigger.current = true;
        callback();
      }
    };

    window.addEventListener('scroll', handleScroll);

    return () => {
      window.removeEventListener('scroll', handleScroll);
    };
  }, [callback, threshold]);

  return isTrigger;
};

export default useOnScrollToBottom;
