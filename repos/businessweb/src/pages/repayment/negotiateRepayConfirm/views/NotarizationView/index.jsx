import './index.less';

import PropTypes from 'prop-types';
import { useEffect } from 'react';

import { PicComponent } from '../../components';

const NotarizationView = (props) => {
  const prefixCls = 'notarizationView';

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

NotarizationView.propTypes = {
  picProps: PropTypes.object,
};

export default NotarizationView;
