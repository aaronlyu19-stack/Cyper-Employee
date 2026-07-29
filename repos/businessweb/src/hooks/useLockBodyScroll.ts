import { useEffect, useRef } from 'react';

// 纯函数：安全获取 document
const getDocument = (): Document | null => {
  if (typeof document === 'undefined') return null;
  return document;
};

// 纯函数：安全获取 body
const getBodyElement = (doc: Document | null): HTMLBodyElement | null => {
  if (!doc) return null;
  const body = doc.body as HTMLBodyElement | null;
  return body && body.tagName === 'BODY' ? body : null;
};

// 纯函数：计算当前滚动位置
const computeScrollTop = (
  doc: Document | null,
  body: HTMLBodyElement | null,
): number => {
  if (!doc || !body) return 0;
  const { scrollingElement, documentElement } = doc;
  if (scrollingElement) return scrollingElement.scrollTop;
  const pageYOffset = typeof window !== 'undefined' ? window.pageYOffset : 0;
  const docElScrollTop = documentElement ? documentElement.scrollTop : 0;
  const bodyScrollTop = body.scrollTop || 0;
  return Math.max(pageYOffset, docElScrollTop, bodyScrollTop);
};

/**
 * 锁定/解锁页面滚动，防止滚动穿透
 * locked 为 true 时锁定，false 时解锁；组件卸载时自动恢复
 */
export function useLockBodyScroll(locked: boolean): void {
  const savedScrollTopRef = useRef<number>(0);

  useEffect(() => {
    const allowBodyScrolling = () => {
      const doc = getDocument();
      const body = getBodyElement(doc);
      if (!doc || !body) return;
      body.style.removeProperty('top');
      body.style.removeProperty('position');
      body.style.removeProperty('width');
      const savedScrollTop = savedScrollTopRef.current;
      if (savedScrollTop) {
        const { scrollingElement, documentElement } = doc;
        if (scrollingElement) {
          scrollingElement.scrollTop = savedScrollTop;
        } else {
          body.scrollTop = savedScrollTop;
          if (documentElement) documentElement.scrollTop = savedScrollTop;
        }
        savedScrollTopRef.current = 0;
      }
    };

    const forbidBodyScrolling = () => {
      const doc = getDocument();
      const body = getBodyElement(doc);
      if (!doc || !body) return;
      savedScrollTopRef.current = computeScrollTop(doc, body);
      body.style.top = `-${savedScrollTopRef.current}px`;
      body.style.position = 'fixed';
      body.style.width = '100%';
    };

    if (locked) {
      forbidBodyScrolling();
    } else {
      allowBodyScrolling();
    }

    return () => {
      // 若在锁定期间卸载，确保滚动状态恢复
      if (locked) {
        allowBodyScrolling();
      }
    };
  }, [locked]);
}
