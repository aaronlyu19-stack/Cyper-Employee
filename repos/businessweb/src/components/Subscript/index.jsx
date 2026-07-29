import React from 'react';
import './styles.less';

const Subscript = ({ dataSource }) => {
  const clsPrefix = 'subscript-container';

  return (
    <div className={clsPrefix}>
      <div className={`${clsPrefix}__center`}>{dataSource}</div>
    </div>
  );
};

export default Subscript;
