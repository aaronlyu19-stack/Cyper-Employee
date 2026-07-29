import ShuheAPI from '@shuhejs/shuheapi';
import { ReactNode } from 'react';

import styles from './style.less';

const BACK_ICON = `data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAA2CAYAAACMRWrdAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAADISURBVHgB7drBCcJAEEbhGStICSnBEizBjrQEO7AVS0gHawfawTiCiyDuQnLKC/8Hwx5yySOXJIyZsLitUEQc8hhyJne/2xZk1Cm+Ss7e6H6iqquRNaLeLkbViSo5oxEpikJRFIqiUBSFoig6UY+tRjE/QxRFoSgKRVEoioQQtbOZ8uaHxqXnZ7gy7tx4aiWo74GV4qgUR6U4KsVRKY5KcVSKo1IcleKoFEfVieMuiVWNOPZaX/UnbtFP2LWuzh7zGHNu7j7ZAi/NxbCIZjq0aQAAAABJRU5ErkJggg==`;

interface ICustomNavBarProps {
  title: string | ReactNode;
  rightLabel?: string | ReactNode;
  rightClick?: Function;
  className?: string;
  textStyle?: 'light' | 'dark';
  backClick?: Function;
}
const NavBarCustom = (props: ICustomNavBarProps) => {
  const {
    title,
    rightLabel,
    rightClick,
    className = '',
    textStyle = 'light',
    backClick,
  } = props;
  return (
    <div
      className={`${className} ${styles.navContainer} ${
        textStyle === 'dark' ? styles.navContainerDarkText : ''
      }`}
    >
      <div className={styles.navLeft}>
        <img
          alt=""
          className={styles.navLeftImg}
          src={textStyle === 'dark' ? BACK_ICON : BACK_ICON} // 后续找到黑色素材替换到对应位置
          onClick={() => {
            if (backClick) {
              backClick();
            } else {
              ShuheAPI.popWindow();
            }
          }}
        />
      </div>
      <div className={styles.navCenter}>{title}</div>
      <div
        className={styles.navRight}
        onClick={() => {
          rightClick && rightClick();
        }}
      >
        {rightLabel || ''}
      </div>
    </div>
  );
};

export default NavBarCustom;
