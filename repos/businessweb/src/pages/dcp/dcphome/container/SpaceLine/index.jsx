import React from 'react';
import { SingletonPublish } from '@/designs';
import './styles.less';

const SpaceLine = ({ dataSource = {} }) => {
  const { noRenderComponentByTitleBar, rc = [] } = dataSource;

  let renderComponentByRelatedComponent = rc.length === 0;
  rc.forEach((item) => {
    renderComponentByRelatedComponent = dataSource[`renderComponentByRelatedComponent${item}`] || renderComponentByRelatedComponent;
  });

  return !noRenderComponentByTitleBar && renderComponentByRelatedComponent ? <div className="space-container" /> : null;
};

export default SpaceLine;
