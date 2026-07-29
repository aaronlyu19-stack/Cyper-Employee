import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

const prefixCls = 'repayment-result-detail';

function Result({ dataSource, hasHervyLine, successInfo }) {
  const { repayResultBannerInfo, repayResultInfo } = dataSource;
  const { repayResultSuccessBannerInfo, repayResultSuccessInfo, isSuccess } =
    successInfo;

  const bannerInfo = isSuccess
    ? repayResultSuccessBannerInfo
    : repayResultBannerInfo;
  const resultInfo = isSuccess ? repayResultSuccessInfo : repayResultInfo;

  // eslint-disable-next-line react/prop-types
  const getListItm = (
    { itemKey, itemContent, description },
    hasBorder = true,
  ) => (
    <div
      className={`${prefixCls}-list-itm ${
        hasBorder ? 'list-itm-border' : 'list-itm-no-border'
      }`}
    >
      <div className="repayment-flex-center-between">
        <span className="key" dangerouslySetInnerHTML={{ __html: itemKey }} />
        <span
          className="value number repayment-center"
          dangerouslySetInnerHTML={{ __html: decodeURI(itemContent) }}
        />
      </div>
      {description && (
        <div className="repayment-flex-end">
          <span
            className="desc"
            dangerouslySetInnerHTML={{ __html: description }}
          />
        </div>
      )}
    </div>
  );

  return (
    <div className={`${prefixCls}`}>
      {bannerInfo && JSON.stringify(bannerInfo) !== '{}' ? (
        <div
          className={`${prefixCls}-privilege repayment-center`}
          style={{
            backgroundImage: `url(${bannerInfo.deductBackgroundImageUrl})`,
          }}
        >
          <div
            className={`${prefixCls}-privilege_title`}
            dangerouslySetInnerHTML={{
              __html: bannerInfo.deductContentMarkDown,
            }}
          />
        </div>
      ) : null}
      <div
        className={`${prefixCls}-list ${
          hasHervyLine ? 'hervy-top-line' : 'normal-top-line'
        }`}
      >
        {(resultInfo ? resultInfo.repayAmountDetailItemList || [] : []).map(
          (itm, idx) => (
            <React.Fragment key={idx}>
              {getListItm(itm, idx === 0)}
            </React.Fragment>
          ),
        )}
        {(resultInfo ? resultInfo.repayOrderInfoList || [] : []).map(
          (itm, idx) => (
            <React.Fragment key={idx}>{getListItm(itm, true)}</React.Fragment>
          ),
        )}
        {(resultInfo ? resultInfo.repayWayInfoList || [] : []).map(
          (itm, idx) => (
            <React.Fragment key={idx}>{getListItm(itm, true)}</React.Fragment>
          ),
        )}
      </div>
    </div>
  );
}

Result.propTypes = {
  dataSource: PropTypes.shape(),
  hasHervyLine: PropTypes.bool,
  successInfo: PropTypes.shape(),
};

Result.defaultProps = {
  dataSource: {},
  hasHervyLine: true,
  successInfo: {},
};

export default Result;
