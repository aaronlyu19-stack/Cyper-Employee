import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';
import { Banner } from '../../../components';
import { getBannerInfo } from '../../../services';
import './style.less';

const preCls = 'public-result';

const PublicResult = ({ Loading }) => {
  const [bannerData, setBannerData] = useState({});

  useEffect(() => {
    document.getElementsByTagName('body')[0].setAttribute('style', 'top: 0 !important');
  }, []);

  useEffect(() => {
    try {
      getBannerInfo('repayment_result').then(({ data }) => {
        const { bannerAdvArray = [] } = data;
        setBannerData(bannerAdvArray.length > 0 ? { ...bannerAdvArray[0] } : {});
        Loading.hide();
      });
    } catch ({ message = '' }) {
      console.log(message);
    }
  }, []);

  return (
    <div className={`${preCls} repayment-center`}>
      <div className={`${preCls}-content`}>
        <div className={`${preCls}-content_title`}>
        {/* <img className={`${preCls}-content_title_icon`} src={pendingIcon} alt="" /> */}
            还款处理中...
        </div>
        <div className={`${preCls}-content_desc`}>还款结果将在15分钟内以短信方式通知您</div>
      </div>
      <Banner {...bannerData} />
    </div>
  );
};

PublicResult.propTypes = {
  Loading: PropTypes.shape(),
};

export default PublicResult;
