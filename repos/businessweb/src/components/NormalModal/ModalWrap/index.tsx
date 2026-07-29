import { useDelayVisible } from '@shuhecomp/hooks';
import { useEffect, useRef } from 'react';
import ReactDom from 'react-dom';

import styles from './style.less';

interface IProtalProps {
  mountNode: any;
  children?: React.ReactNode;
}
interface IModalWrap {
  visible: boolean;
  mountNode?: any;
  type?: 'middle' | 'bottom';
  children?: React.ReactNode;
}

export const Protal = (props: IProtalProps) => {
  const { mountNode, children } = props;
  const parentRef = useRef<HTMLElement>(document.body); // 记录父元素

  useEffect(() => {
    const parent =
      mountNode &&
      typeof mountNode === 'object' &&
      mountNode instanceof HTMLElement
        ? mountNode
        : document.body;
    parentRef.current = parent;
  }, [mountNode]);

  return parentRef.current
    ? ReactDom.createPortal(children, parentRef.current)
    : null;
};

const ModalWrap = (props: IModalWrap) => {
  const { visible, mountNode, children, type = 'middle' } = props;
  const delayVisible = useDelayVisible(visible);
  return (
    <Protal mountNode={mountNode}>
      <div
        className={`${styles.modalBox} ${
          delayVisible ? '' : styles.displayNone
        } ${styles[`${type}ModalBox`]} ${
          visible
            ? `businessweb_customer-fade${type === 'bottom' ? '-bg' : ''}-in`
            : `businessweb_customer-fade${type === 'bottom' ? '-bg' : ''}-out`
        }`}
      >
        {type === 'bottom' ? (
          <div
            className={
              visible
                ? 'businessweb_customer-slide-in'
                : 'businessweb_customer-slide-out'
            }
          >
            {children}
          </div>
        ) : (
          <>{children}</>
        )}
      </div>
    </Protal>
  );
};

export default ModalWrap;
