/**
 * 协议组件，当前仅支持传入协议富文本，不支持 url。
 * 2024.01.15：小程序 iOS 环境下 iframe 不支持 srcdoc，所以采用了 document.write 方案来给 iframe 输入内容。
 */
import { debounce } from 'lodash';
import {
  ForwardedRef,
  forwardRef,
  useCallback,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';

import { showToast } from '@/utils';

import Loading2 from '../Loading2';
import styles from './index.less';

interface Props {
  className?: string;
  /** 协议富文本 <body> 标签中的内容 */
  content: string;
  /** 默认 false */
  loading?: boolean;
  /** 签约按钮是否禁用，默认 true */
  disabled?: boolean;
  /** 确认签约 */
  onConfirm?: () => void;
}

export interface Handle {
  /**
   * 将协议滚动指定的相对距离。
   * 入参说明请参考 window.scrollBy 的对应参数：https://developer.mozilla.org/en-US/docs/Web/API/Window/scrollBy。
   */
  scrollBy: (options: { top?: number; left?: number }) => void;
}

const getHtml = (content: string) => {
  return `
    <html>
    <head>
      <meta charset="utf-8">
      <meta name="viewport" content="width=device-width, initial-scale=1, user-scalable=no">
      <meta http-equiv="x-ua-compatible" content="IE=edge,chrome=1" />
      <meta name="format-detection" content="telephone=no" />
      <meta name="apple-mobile-web-app-capable" content="yes">
      <meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
      <link rel="stylesheet" href="https://clientproxy.api.lattebank.com/contract/rsrc/css/vendor/contract-31c7e7456b.css">
      <style>.container { padding: 0; }</style>
    </head>
    <body>${content}</body>
    </html>
  `;
};

const useDisabled = (disabledProp: boolean) => {
  const [disabled, setDisabled] = useState(disabledProp);

  useEffect(() => {
    setDisabled(disabledProp);
  }, [disabledProp]);

  return { disabled, setDisabled };
};

const Contract = (
  {
    className,
    content,
    onConfirm,
    loading,
    disabled: disabledProp = true,
  }: Props,
  ref: ForwardedRef<Handle>,
) => {
  const { disabled, setDisabled } = useDisabled(disabledProp);
  const [iframeKey, setIFrameKey] = useState(0);
  const iframeRef = useRef<HTMLIFrameElement>(null);

  const onLoad = useCallback(() => {
    if (!disabled) {
      return;
    }

    const criticalHeight = 10; // 表示已滚动协议底部的临界高度
    const contentWindow = iframeRef.current!.contentWindow!;
    const viewportHeight = contentWindow.innerHeight;
    const contentHeight = contentWindow.document.documentElement.offsetHeight;

    if (contentHeight <= viewportHeight + criticalHeight) {
      setDisabled(false);
    } else {
      contentWindow.addEventListener(
        'scroll',
        debounce(() => {
          if (
            contentHeight <=
            viewportHeight + criticalHeight + contentWindow.scrollY
          ) {
            setDisabled(false);
          }
        }),
      );
    }
  }, [disabled, setDisabled]);

  useEffect(() => {
    if (content) {
      setIFrameKey((key) => key + 1); // 触发创建新的 iframe
      setTimeout(() => {
        const document = iframeRef.current!.contentDocument!;
        document.open();
        document.write(getHtml(content));
        document.close();
      }, 10);
    }
  }, [content]);

  const handleConfirm = useCallback(() => {
    if (disabled) {
      showToast('请滑动到协议底部');
    } else {
      onConfirm?.();
    }
  }, [disabled, onConfirm]);

  useImperativeHandle(
    ref,
    () => {
      return {
        scrollBy(options) {
          iframeRef.current?.contentWindow?.scrollBy(options);
        },
      };
    },
    [],
  );

  return (
    <div className={`${styles.contract} ${className || ''}`}>
      <div className={styles.container}>
        {content ? (
          <iframe
            key={iframeKey}
            ref={iframeRef}
            className={styles.content}
            onLoad={onLoad}
          />
        ) : null}

        {loading ? <Loading2 className={styles.loading} /> : null}
      </div>

      <div
        className={`${styles.btn} ${disabled ? styles.disabled : ''}`}
        onTouchEnd={handleConfirm}
      >
        同意协议并确认签约
      </div>
    </div>
  );
};

export default forwardRef(Contract);
