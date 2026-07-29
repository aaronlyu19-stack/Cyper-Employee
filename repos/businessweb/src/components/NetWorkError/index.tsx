/*
 * @Descripttion:
 * @version:
 * @Author: Asuhe
 * @Date: 2024-12-06 17:13:03
 * @LastEditors: Asuhe
 * @LastEditTime: 2024-12-06 17:53:49
 */
import React from 'react';

import styles from './style.less';

interface NetworkErrorViewProps {
  title?: string;
  buttonName?: string;
  onButtonClick?: () => void;
  cls?: string;
  imgCls?: string;
}

export const NetworkErrorView: React.FC<NetworkErrorViewProps> = ({
  title = '',
  buttonName = '',
  onButtonClick = () => {},
  cls = '',
  imgCls = '',
}) => {
  return (
    <div className={`${styles.networkErrorView} ${cls}`}>
      <div className={`${styles.networkErrorView__image} ${imgCls}`} />
      {title && <div className={styles.networkErrorView__title}>{title}</div>}
      {buttonName && (
        <div
          className={styles.networkErrorView__button}
          onClick={onButtonClick}
        >
          {buttonName}
        </div>
      )}
    </div>
  );
};
