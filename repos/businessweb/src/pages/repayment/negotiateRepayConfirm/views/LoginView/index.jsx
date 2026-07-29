import './index.less';

import PropTypes from 'prop-types';
import { useEffect } from 'react';

import { PicComponent } from '../../components';

const LoginView = (props) => {
  const prefixCls = 'loginView';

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

LoginView.propTypes = {
  picProps: PropTypes.object,
};

export default LoginView;
