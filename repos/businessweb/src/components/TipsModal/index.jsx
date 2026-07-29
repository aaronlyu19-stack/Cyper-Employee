import './index.less';

import ModalWrapper from '../ModalWrapper';

const TipsModal = ({ title = '', content = '', btns = [] }) => {
  const prefixCls = 'commonTipsModal';

  const renderBtns = (btn, idx, origin) => {
    const btnPrefixCls = `${prefixCls}__btns__itm`;
    const singleBtnCls = `${prefixCls}__btns__singleBtn`;
    const primaryBtnCls = `${prefixCls}__btns__primary`;
    const isSingleBtn = origin.length === 1;

    const { text, onClick } = btn || {};

    const handleBtnClick = () => {
      onClick && onClick();
    };

    if (isSingleBtn) {
      return text ? (
        <div key={idx} className={singleBtnCls} onClick={handleBtnClick}>
          {text}
        </div>
      ) : null;
    } else {
      return text ? (
        <div
          key={idx}
          className={`${btnPrefixCls} ${idx === 1 ? primaryBtnCls : ''}`}
          onClick={handleBtnClick}
        >
          {text}
        </div>
      ) : null;
    }
  };

  return (
    <div className={prefixCls}>
      {title && (
        <div
          className={`${prefixCls}__title`}
          dangerouslySetInnerHTML={{ __html: title }}
        />
      )}
      <div
        className={`${prefixCls}__content`}
        dangerouslySetInnerHTML={{ __html: content }}
      />
      <div className={`${prefixCls}__btns`}>{btns?.map(renderBtns)}</div>
    </div>
  );
};

export default ModalWrapper(TipsModal);
