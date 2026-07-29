import './style.less';

import { Dialog } from '@shuhecomp/mobile-plus';

import { useLockBodyScroll } from '@/hooks/useLockBodyScroll';

const prefixCls = 'repayment-tip-modal';

interface ITipProps {
  title?: string;
  content?: string;
  buttons?: Array<{ name: string; type: string; onClick: () => void }>;
  className?: string;
}

function Tip({
  title = '',
  content = '',
  buttons = [],
  className = '',
}: ITipProps) {
  return (
    <div className={`${prefixCls} ${className}`}>
      {title && <div className={`${prefixCls}-title`}>{title}</div>}
      <div className={`${prefixCls}-content`}>
        <div dangerouslySetInnerHTML={{ __html: content }} />
      </div>
      <div className={`${prefixCls}-button`}>
        {buttons.map((item) => (
          <div
            className={`button ${item.type || 'primary'}-button button_${
              buttons.length
            }`}
            key={item.name}
            onClick={item.onClick}
          >
            {item.name}
          </div>
        ))}
      </div>
    </div>
  );
}

interface ITipModalProps extends ITipProps {
  visible: boolean;
  onClose: () => void;
}

const TipModal = (props: ITipModalProps) => {
  const {
    visible = false,
    onClose,
    title = '',
    content = '',
    buttons = [],
    className = '',
  } = props;

  useLockBodyScroll(visible);

  return (
    <Dialog
      visible={visible}
      onClose={onClose}
      footerNode={null}
      headerNode={null}
      maskClassName={`${prefixCls}-mask`}
      dialogClassName={`${prefixCls}-modalContainer`}
      dialogWrapClassName={`${prefixCls}-modalWrap`}
      dialogBodyClassName={`${prefixCls}-modalBody`}
      destroyOnClose
      maskAnimation="fade"
      dialogAnimation="fade"
    >
      <Tip
        title={title}
        content={content}
        buttons={buttons}
        className={className}
      />
    </Dialog>
  );
};

export default TipModal;
