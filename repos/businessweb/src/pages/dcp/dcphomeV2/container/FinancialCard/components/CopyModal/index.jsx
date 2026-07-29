import './index.less';

import { ModalWrapper } from '@/components';

const CopyModal = (props) => {
  const prefixCls = 'copyModal';
  const { content, ok, cancel } = props || {};

  const handleCancle = () => {
    cancel && cancel();
  };

  const handleOk = () => {
    ok && ok();
  };

  return (
    <div className={prefixCls}>
      <div className={`${prefixCls}-title`}>您的卡号为</div>
      {content && <div className={`${prefixCls}-content`}>{content}</div>}
      <div className={`${prefixCls}-footer`}>
        <div
          className={`${prefixCls}-footer__cancelBtn`}
          onClick={handleCancle}
        >
          取消
        </div>
        <div className={`${prefixCls}-footer__okBtn`} onClick={handleOk}>
          复制
        </div>
      </div>
    </div>
  );
};

export default ModalWrapper(CopyModal);
