import './styles.less';

import WithModal from '../WithModal';

const prefixCls = 'dcp-settle-modal';

const ModalSettle = ({ title, content = '', desc, buttons = [], bgUrl }) => {
  return (
    <div className={`${prefixCls}`}>
      {bgUrl && (
        <div className={`${prefixCls}-header`}>
          <img src={bgUrl} alt="" />
        </div>
      )}
      {title && (
        <div className={`${prefixCls}-title`}>
          <div dangerouslySetInnerHTML={{ __html: title }} />
        </div>
      )}
      {content && (
        <div className={`${prefixCls}-content`}>
          <div dangerouslySetInnerHTML={{ __html: content }} />
        </div>
      )}
      {desc && (
        <div className={`${prefixCls}-desc`}>
          <div dangerouslySetInnerHTML={{ __html: desc }} />
        </div>
      )}
      <div className={`${prefixCls}-button`}>
        {buttons.map((item, idx) => (
          <div
            className={`button ${
              idx === buttons.length - 1 ? 'primary' : 'default'
            }-button button_${buttons.length}`}
            key={item.name}
            onClick={item.onClick}
          >
            {item.name}
          </div>
        ))}
      </div>
    </div>
  );
};

export default WithModal(ModalSettle);
