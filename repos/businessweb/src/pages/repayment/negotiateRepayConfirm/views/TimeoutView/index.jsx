import './index.less';

import PropTypes from 'prop-types';
import { useEffect } from 'react';

import { PicComponent } from '../../components';

const TimeoutView = (props) => {
  const prefixCls = 'timeoutView';

  const { picProps = {} } = props || {};

  useEffect(() => {
    // 获取用户信息
  }, []);

  return (
    <div className={prefixCls}>
      <PicComponent {...picProps} />
    </div>
  );
};

TimeoutView.propTypes = {
  picProps: PropTypes.object,
};

export default TimeoutView;
