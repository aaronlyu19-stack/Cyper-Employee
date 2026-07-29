import React from 'react';
import Subscript from '../../../Subscript';
import { ExposureHoc } from '@/components';
import { COMPONENT_TYPE } from '@/pages/dcp/dcphome/constants/index';
import './styles.less';

const ShortcutEntryItem = ({ itemData, itemWidth, displayStyle, onItemClick, exposureId, itemIdx }) => {
  const clsPrefix = 'shortcut-entry';

  return (
    <div id={`shortcut-entry-item-${exposureId}`} data-exposure-id={exposureId} className={`${clsPrefix}__item`} style={{ width: `${itemWidth}%` }} onClick={() => onItemClick(itemData, itemIdx)}>
      <div className={`${clsPrefix}__item-icon`} style={{ backgroundImage: `url(${itemData.iconSrc})` }} />
      {itemData.cornerMarkText && <Subscript dataSource={itemData.cornerMarkText} />}
      <div className={`${clsPrefix}__item-title`}>{itemData.title}</div>
    </div>
  );
};

export default ExposureHoc(ShortcutEntryItem);
