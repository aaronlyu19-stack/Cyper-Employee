import React, { useMemo } from 'react';

import { default as Button } from '@/components/Button';
import Dialog from '@/components/Dialog';
import { formatRichText } from '@/utils/richText';

import styles from './index.less';

export enum DialogContentType {
  HTML,
  TEXT,
}

export interface ICommonModalProps {
  visible: boolean;
  content?: React.ReactNode | string;
  title?: string;
  onCancelTxt?: string;
  onCancel?: () => void;
  onOk?: () => void;
  onOkTxt?: string;
}

export default function CommonModal(props: ICommonModalProps) {
  const {
    visible,
    title,
    content,
    onCancelTxt,
    onCancel,
    onOk,
    onOkTxt = '我知道了',
  } = props;

  const headNode = useMemo(
    () => (title ? <div className={styles.modalTitle}>{title}</div> : null),
    [title],
  );

  const setFooterNode = () => {
    const footerCls = onCancelTxt ? styles.rowBetween : styles.rowCenter;
    return (
      <div className={footerCls}>
        {onCancelTxt && (
          <Button type="default" size="small" onClick={onCancel}>
            {onCancelTxt}
          </Button>
        )}
        <Button size="small" type="primary" onClick={onOk}>
          {onOkTxt}
        </Button>
      </div>
    );
  };

  const dialogClassName = useMemo(() => {
    const classNames: string[] = [];
    classNames.push(styles.modalContainer);
    title && classNames.push(styles['title-modalContainer']);
    return classNames.join(' ');
  }, [title]);

  return (
    <Dialog
      visible={visible}
      mask
      maskClosable
      destroyOnClose
      dialogAnimation="fade"
      markAnimation="fade"
      headerNode={headNode}
      footerNode={setFooterNode()}
      dialogClassName={dialogClassName}
      dialogWrapClassName={styles.modalWrap}
    >
      <div className={styles.container}>
        {typeof content === 'string' ? (
          <div
            className={styles.txtContent}
            dangerouslySetInnerHTML={{
              __html: formatRichText(content),
            }}
          />
        ) : (
          <>{content}</>
        )}
      </div>
    </Dialog>
  );
}
