/**
 * 函数式调用的提示弹窗
 * 基于 ModalTip 封装，支持 showTip(content) 命令式调用
 */
import ReactDOM from 'react-dom';

import ModalTip from '@/pages/repayment/components/modal/Tip';

interface ShowTipOptions {
  /** 弹窗标题 */
  title?: string;
  /** 弹窗内容 */
  content: string;
  /** 按钮文案 */
  buttonText?: string;
}

let tipContainer: HTMLDivElement | null = null;

function unmount() {
  if (tipContainer) {
    ReactDOM.unmountComponentAtNode(tipContainer);
    tipContainer.remove();
    tipContainer = null;
  }
}

function hide(options: ShowTipOptions) {
  if (!tipContainer) return;
  const { title, content, buttonText = '我知道了' } = options;

  // 先 visible=false 触发退出动画，动画结束后卸载
  ReactDOM.render(
    <ModalTip
      visible={false}
      title={title}
      content={content || '-'}
      onClose={() => {}}
      buttons={[{ name: buttonText, type: 'primary', onClick: () => {} }]}
    />,
    tipContainer,
  );
  setTimeout(unmount, 350);
}

function render(options: ShowTipOptions) {
  const { title, content, buttonText = '我知道了' } = options;

  if (!tipContainer) {
    tipContainer = document.createElement('div');
    document.body.appendChild(tipContainer);
  }

  const onClose = () => hide(options);

  ReactDOM.render(
    <ModalTip
      visible
      title={title}
      content={content || '-'}
      onClose={onClose}
      buttons={[
        {
          name: buttonText,
          type: 'primary',
          onClick: onClose,
        },
      ]}
    />,
    tipContainer,
  );
}

/**
 * 函数式调用提示弹窗
 * @param content 提示内容，支持字符串或配置对象
 */
export function showTip(content: string | ShowTipOptions) {
  if (typeof content === 'string') {
    render({ content });
  } else {
    render(content);
  }
}
