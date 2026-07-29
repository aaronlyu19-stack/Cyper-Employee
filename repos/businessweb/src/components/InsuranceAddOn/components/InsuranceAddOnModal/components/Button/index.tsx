import clsx from 'clsx';
import { useRef } from 'react';

import TriangleIcon from './imgs/cornermark.svg';
import styles from './index.less';

export interface IButtonEventParams {
  /** 按钮文案 */
  text: string;
  /** 按钮是否处于禁用状态 */
  disabled: boolean;
}

interface ICornerMark {
  text: string | React.ReactNode;
}

export interface IButtonProps {
  type?: 'primary' | 'default';
  disabled?: boolean;
  btnClassName?: string;
  btnStyle?: React.CSSProperties;
  children?: React.ReactNode;
  cornerMark?: ICornerMark;
  onClick?: (
    e: React.MouseEvent<HTMLButtonElement> & IButtonEventParams,
  ) => void;
}

export function Button(props: IButtonProps) {
  const {
    type = 'default',
    disabled = false,
    btnClassName,
    btnStyle = {},
    onClick,
    cornerMark = {} as ICornerMark,
  } = props;

  const getClassName = () => {
    return clsx(
      styles[`${type}-btn`],
      disabled && styles.disabledType,
      btnClassName,
    );
  };

  const mainBtnRef = useRef<HTMLSpanElement>(null);

  const handleOnClick: React.MouseEventHandler<HTMLButtonElement> = (e) => {
    onClick?.(
      Object.assign(Object.create(e), {
        text: mainBtnRef.current?.innerText,
        disabled,
      }),
    );
  };

  const hasCornerMark = Boolean(cornerMark.text);

  if (hasCornerMark) {
    return (
      <div className={clsx(styles.btnContainer)}>
        <button
          type="button"
          className={getClassName()}
          style={btnStyle}
          onClick={handleOnClick}
        >
          <span ref={mainBtnRef}>{props.children}</span>
        </button>
        {hasCornerMark && <CornerMark {...cornerMark} />}
      </div>
    );
  }

  return (
    <button
      type="button"
      className={getClassName()}
      style={btnStyle}
      onClick={handleOnClick}
    >
      <span ref={mainBtnRef}>{props.children}</span>
    </button>
  );
}

type ICornerMarkProps = ICornerMark;
// 角标
function CornerMark(props: ICornerMarkProps) {
  const { text } = props;

  const cornerMarkRef = useRef<HTMLDivElement>(null);

  if (!text) return null;

  const isString = typeof text === 'string';

  return (
    <div className={styles.cornerMarkContainer}>
      <div className={styles.cornerMark} ref={cornerMarkRef}>
        {isString ? <span dangerouslySetInnerHTML={{ __html: text }} /> : text}
      </div>
      <img alt="img" className={styles.triangleIcon} src={TriangleIcon} />
    </div>
  );
}
