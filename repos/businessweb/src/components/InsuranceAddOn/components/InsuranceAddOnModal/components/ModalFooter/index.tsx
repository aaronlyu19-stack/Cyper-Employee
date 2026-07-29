import { useMemoizedFn } from '@shuhecomp/hooks';
import clsx from 'clsx';
import { useState } from 'react';

import { formatRichText } from '@/utils/richText';

import { ButtonLayoutType } from '../../constants';
import selectedIcon from '../../img/selected.svg';
import unselectedIcon from '../../img/unselected.svg';
import { IButtonConfig } from '../../types';
import { Button } from '../Button';
import styles from './index.less';

interface IModalFooterProps {
  /** 按钮布局类型 */
  layout: string;
  /** 提交按钮配置 */
  submitButton: IButtonConfig;
  /** 取消按钮配置 */
  cancelButton?: IButtonConfig;
  /** 协议文案（支持富文本） */
  protocolDesc?: string;
  /** 协议勾选状态（外部控制） */
  agreed?: boolean;
  /** 设置协议勾选状态 */
  onAgreedChange?: (agreed: boolean) => void;
}

/**
 * 弹窗底部组件
 * 根据不同的布局类型渲染不同的按钮组合
 */
export const ModalFooter = ({
  layout,
  submitButton,
  cancelButton,
  protocolDesc,
  agreed: externalAgreed,
  onAgreedChange,
}: IModalFooterProps) => {
  const footerClassName = clsx(styles.footer, styles[`footer-${layout}`]);

  // 协议勾选状态（支持外部控制）
  const [internalAgreed, setInternalAgreed] = useState(false);
  const agreed = externalAgreed !== undefined ? externalAgreed : internalAgreed;

  // 切换协议勾选状态
  const toggleAgreed = useMemoizedFn(() => {
    const newValue = !agreed;
    if (externalAgreed !== undefined && onAgreedChange) {
      onAgreedChange(newValue);
    } else {
      setInternalAgreed(newValue);
    }
  });

  // 渲染提交按钮
  const renderSubmitButton = (customClassName?: string) => {
    const btnStyle = submitButton.imageUrl
      ? { backgroundImage: `url(${submitButton.imageUrl})` }
      : undefined;

    return (
      <Button
        type="primary"
        cornerMark={{ text: submitButton.cornerMark || '' }}
        btnClassName={clsx(styles[`footer-${layout}-submit`], customClassName)}
        btnStyle={btnStyle}
        onClick={submitButton.onClick}
      >
        <span
          dangerouslySetInnerHTML={{
            __html: formatRichText(submitButton.text),
          }}
        />
        {submitButton.suffixText && (
          <span className={styles[`footer-${layout}-submitSuffix`]}>
            {submitButton.suffixText}
          </span>
        )}
      </Button>
    );
  };

  // 渲染取消按钮
  const renderCancelButton = (customClassName?: string) => {
    if (!cancelButton) return null;

    const _btnStyle = cancelButton.imageUrl
      ? { backgroundImage: `url(${cancelButton.imageUrl})` }
      : undefined;

    // 上开下关布局时，取消按钮不传入按钮背景图，不可配置
    const btnStyle = layout === ButtonLayoutType.SKXG ? undefined : _btnStyle;

    return (
      <Button
        type="default"
        btnClassName={clsx(styles[`footer-${layout}-cancel`], customClassName)}
        btnStyle={btnStyle}
        onClick={cancelButton.onClick}
      >
        <div
          dangerouslySetInnerHTML={{
            __html: formatRichText(cancelButton.text),
          }}
        />
      </Button>
    );
  };

  // 根据布局类型渲染不同的按钮组合
  const renderButtonsByLayout = () => {
    switch (layout) {
      case ButtonLayoutType.YSGB:
        // 只有提交按钮 + 右上角关闭图标
        return renderSubmitButton();

      case ButtonLayoutType.SKXG:
        // 上方提交按钮 + 下方取消按钮
        return (
          <>
            {renderSubmitButton()}
            {renderCancelButton()}
          </>
        );

      default:
        return renderSubmitButton();
    }
  };

  return (
    <div className={styles.footerWrapper}>
      {!!protocolDesc && (
        <div className={styles.protocolContainer}>
          <div className={styles.protocolWrapper} onClick={toggleAgreed}>
            {/* 绝对定位的勾选框图片 */}
            <img
              src={agreed ? selectedIcon : unselectedIcon}
              alt="checkbox"
              className={styles.protocolCheckbox}
            />
            {/* 图片占位 span */}
            <span className={styles.protocolIconPlaceholder} />
            {/* 协议文案 */}
            <span
              className={styles.protocolText}
              dangerouslySetInnerHTML={{
                __html: formatRichText(protocolDesc),
              }}
            />
          </div>
        </div>
      )}
      <div className={footerClassName}>{renderButtonsByLayout()}</div>
    </div>
  );
};
