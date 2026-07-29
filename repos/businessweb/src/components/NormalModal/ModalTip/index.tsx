import { useEffect, useRef, useState } from 'react';

import ModalWrap from '../ModalWrap';
import styles from './style.less';

const widthRatio = (document.body.clientWidth || 375) / 100;

interface IButtonConfig {
  name: string;
  onClick: Function;
  type?: 'default' | 'primary';
}
interface IModalTipProps {
  visible: boolean;
  title: string | React.ReactNode;
  content: string | React.ReactNode;
  buttons: [IButtonConfig];
  className?: string;
  mountNode?: any;
}

const ModalTip = (props: IModalTipProps) => {
  const {
    visible,
    title = '',
    content = '',
    buttons = [],
    className = '',
    mountNode,
  } = props;

  const contentRef = useRef<HTMLDivElement>(null);
  const [isContentOverflow, setIsContentOverflow] = useState(false);

  useEffect(() => {
    if (contentRef.current) {
      const lineHeightVw = 24 / widthRatio; // 每行高度
      const maxLines = 3; // 最大行数
      const maxHeight = lineHeightVw * maxLines;
      const contentHeightVw = contentRef.current.offsetHeight / widthRatio;
      setIsContentOverflow(contentHeightVw > maxHeight);
    }
  }, [content]);

  const getContentClassName = () => {
    return isContentOverflow ? styles.contentV2 : styles.content;
  };

  const getButtonBoxClassName = () => {
    const cls = [styles.buttonBox];
    if (isContentOverflow) {
      cls.push(styles.buttonBoxBottom);
    }
    return cls.join(' ');
  };

  return (
    <ModalWrap type={'middle'} visible={visible} mountNode={mountNode}>
      <div className={`${styles.repaymentTipModal} ${className}`}>
        {title && <div className={styles.title}>{title}</div>}
        <div ref={contentRef} className={getContentClassName()}>
          {typeof content === 'string' ? (
            <div dangerouslySetInnerHTML={{ __html: content }} />
          ) : (
            content
          )}
        </div>
        <div className={getButtonBoxClassName()}>
          {buttons?.map((item: IButtonConfig) => (
            <div
              className={`${styles.button} ${
                item.type === 'default'
                  ? styles.defaultButton
                  : styles.primaryButton
              } ${buttons?.length > 1 ? styles.buttonTwo : styles.buttonOne}`}
              key={item?.name}
              onClick={() => {
                item?.onClick?.();
              }}
            >
              {item.name}
            </div>
          ))}
        </div>
      </div>
    </ModalWrap>
  );
};

export default ModalTip;
