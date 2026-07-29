import './styles.less';

import React from 'react';

const SpaceLine = ({ dataSource = {} }) => {
  const { noRenderComponentByTitleBar, rc = [] } = dataSource;

  let renderComponentByRelatedComponent = rc.length === 0;
  rc.forEach((item) => {
    renderComponentByRelatedComponent =
      dataSource[`renderComponentByRelatedComponent${item}`] ||
      renderComponentByRelatedComponent;
  });

  return !noRenderComponentByTitleBar && renderComponentByRelatedComponent ? (
    <div className="space-container" />
  ) : null;
};

export default SpaceLine;
