import './style.less';

const prefixCls = 'tipBar';

interface TipBarProps {
  btnItem: {
    text?: string;
    light?: boolean;
    onClick?: () => void;
  };
  tipTitle?: string;
  tipContent?: string;
}

function TipBar(props: TipBarProps) {
  const { btnItem = {}, tipTitle = '', tipContent = '' } = props;

  return (
    <div className="repayment-result-tip-bar">
      <div className={prefixCls}>
        <div className={`${prefixCls}-left`}>
          {tipTitle && (
            <div
              className={`${prefixCls}-left_title`}
              dangerouslySetInnerHTML={{ __html: tipTitle }}
            />
          )}
          {tipContent && (
            <div
              className={`${prefixCls}-left_content`}
              dangerouslySetInnerHTML={{ __html: tipContent }}
            />
          )}
        </div>
        <div className={`${prefixCls}-right`}>
          {btnItem.text && (
            <div
              className={`${prefixCls}-right_btn ${prefixCls}-right_${
                btnItem.light ? 'on' : 'off'
              }`}
              onClick={btnItem.onClick}
            >
              {btnItem.text}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default TipBar;
