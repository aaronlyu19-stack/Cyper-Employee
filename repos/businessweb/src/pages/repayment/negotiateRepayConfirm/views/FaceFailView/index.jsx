import './index.less';

import PropTypes from 'prop-types';
import { useEffect } from 'react';

import { PicComponent } from '../../components';

const FaceFailView = (props) => {
  const prefixCls = 'faceFailView';

  const { picProps = {} } = props || {};

  useEffect(() => {
    // xx曝光
  }, []);

  return (
    <div className={prefixCls}>
      <PicComponent {...picProps} />
    </div>
  );
};

FaceFailView.propTypes = {
  picProps: PropTypes.object,
};

export default FaceFailView;
