import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import { ACTIVE, getRepayBannerPoint } from '../../contant';

const prefixCls = 'repayment-result-banner';

function Banner({ status = '', title = '', imageUrl = '', jumpUrl = '' }) {
  useEffect(() => {
    getRepayBannerPoint({ status, title, event: ACTIVE.EXPOSURE, url: '' });
  }, []);

  const banClick = () => {
    getRepayBannerPoint({ status, title, event: ACTIVE.CLICK, url: jumpUrl });
  };

  return (
    <div className={prefixCls}>
      <img
        className={`${prefixCls}_img`}
        alt={title}
        src={imageUrl}
        onClick={banClick}
      />
    </div>
  );
}

Banner.propTypes = {
  jumpUrl: PropTypes.string,
  status: PropTypes.string,
  title: PropTypes.string,
  imageUrl: PropTypes.string,
};

export default Banner;
