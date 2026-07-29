import React from 'react';
import { SAFE_PAGE_DATA } from '@/constant';
import './style.less';

/**
 * 安全页
 */
const SafePage = ({ dataSource = SAFE_PAGE_DATA.HTTP_ERROR, onReload }) => {
  const { icon, descText, btnText } = dataSource;

  return (
    <div className="safe-page-container">
      <img className="safe-page-container__img" src={icon} />
      <div className="safe-page-container__desc">{descText}</div>
      {btnText && (
        <div className="safe-page-container__btn" onClick={onReload}>
          {btnText}
        </div>
      )}
    </div>
  );
};
export default SafePage;
