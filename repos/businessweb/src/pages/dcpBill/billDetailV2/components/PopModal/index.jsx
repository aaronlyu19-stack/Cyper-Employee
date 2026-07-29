import './index.less';

import { withModal } from '../../../hoc';
import { closeModalIcon } from '../../../imgs';

const PopModal = ({ dataSource, onCancel, title }) => {
  const prefixCls = 'billDetailV2-popModal';

  const {
    statusRichText = '',
    repayAmountStr = '',
    upperPartInfo = [],
    lowerPartInfo = [],
  } = dataSource;

  const renderModalHeader = () => {
    const headerPrefixCls = `${prefixCls}-header`;

    return (
      <div className={headerPrefixCls}>
        <div className={`${headerPrefixCls}__title`}>{title || '分期详情'}</div>
        <img
          className={`${headerPrefixCls}__closeIcon`}
          src={closeModalIcon}
          alt="#"
          onClick={onCancel}
        />
      </div>
    );
  };

  const renderListItm = (itm, idx) => {
    const listPrefixCls = `${prefixCls}-content-list-itm`;
    const { itemCaption = '', itemContent = '', itemTag = '' } = itm || {};
    const isPenaltyInterest = itemCaption === '罚息';
    const styles = {
      color: '#E02020',
    };
    return (
      <div key={idx} className={listPrefixCls}>
        <div className={`${listPrefixCls}-left`}>{itemCaption}</div>
        <div className={`${listPrefixCls}-right`}>
          {itemTag && (
            <div
              className={`${listPrefixCls}-right__tag`}
              dangerouslySetInnerHTML={{ __html: itemTag }}
            />
          )}
          <div
            className={`${listPrefixCls}-right__desc`}
            style={isPenaltyInterest ? styles : {}}
            dangerouslySetInnerHTML={{ __html: itemContent }}
          />
        </div>
      </div>
    );
  };

  const renderModalContent = () => {
    const contentPrefixCls = `${prefixCls}-content`;

    return (
      <div className={contentPrefixCls}>
        <div className={`${contentPrefixCls}-topCard`}>
          <div
            className={`${contentPrefixCls}-topCard__repayStatus`}
            dangerouslySetInnerHTML={{ __html: statusRichText }}
          />
          <div
            className={`${contentPrefixCls}-topCard__repayAmount`}
            dangerouslySetInnerHTML={{ __html: repayAmountStr }}
          />
        </div>
        <div className={`${contentPrefixCls}-listCard`}>
          <div className={`${contentPrefixCls}-listCard__topArea`}>
            {upperPartInfo.map(renderListItm)}
          </div>
          <div className={`${contentPrefixCls}-listCard__bottomArea`}>
            {lowerPartInfo.map(renderListItm)}
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className={prefixCls}>
      {renderModalHeader()}
      {renderModalContent()}
    </div>
  );
};

export default withModal(PopModal);
