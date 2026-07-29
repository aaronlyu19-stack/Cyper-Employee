import './index.less';

const PicComponent = (props) => {
  const prefixCls = 'picCls';
  const {
    src = '',
    title = '',
    desc = '',
    prompt = '',
    btnConfig = {},
  } = props || {};
  const { btnText = '', btnClick = () => {} } = btnConfig || {};

  const handleBtnClick = (evt) => {
    btnClick && btnClick(evt);
  };

  return src ? (
    <div className={prefixCls}>
      <div className={`${prefixCls}-imgBox`}>
        <img className={`${prefixCls}-imgBox__img`} src={src} alt="" />
      </div>
      {title ? <div className={`${prefixCls}-titleBox`}>{title}</div> : null}
      {desc ? <div className={`${prefixCls}-descBox`}>{desc}</div> : null}
      {prompt ? <div className={`${prefixCls}-promptBox`}>{prompt}</div> : null}
      {btnText ? (
        <div className={`${prefixCls}-btnBox`} onClick={handleBtnClick}>
          {btnText}
        </div>
      ) : null}
    </div>
  ) : null;
};

export default PicComponent;
