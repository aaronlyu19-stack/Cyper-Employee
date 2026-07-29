import './style.less';

interface HeadInfoBoxProps {
  headImg?: string;
  name?: string;
  desc?: string;
}

const prefixCls = 'repayment-result-info-box';

function HeadInfoBox(props: HeadInfoBoxProps) {
  const { headImg = '', name = '', desc = '' } = props;

  return (
    <div className={`${prefixCls}`}>
      {headImg && (
        <div className={`${prefixCls}-img-box`}>
          <img className={`${prefixCls}-img`} src={headImg} alt="" />
        </div>
      )}
      <div className={`${prefixCls}-content`}>
        {name && (
          <div
            className={`${prefixCls}-content_title`}
            dangerouslySetInnerHTML={{ __html: name }}
          />
        )}
        {desc && (
          <div
            className={`${prefixCls}-content_desc`}
            dangerouslySetInnerHTML={{ __html: desc }}
          />
        )}
      </div>
    </div>
  );
}

export default HeadInfoBox;
