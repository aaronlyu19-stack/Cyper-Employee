import { SAFE_PAGE_DATA } from '@/constant/safePage';
import styles from './index.less';

/**
 * 安全页
 */
const SafePage = ({ dataSource = SAFE_PAGE_DATA.HTTP_ERROR, onReload }) => {
  const { icon, descText, btnText } = dataSource;

  return (
    <div className={styles.container}>
      <img className={styles.img} src={icon} />
      <div className={styles.desc}>{descText}</div>
      {btnText && (
        <div className={styles.btn} onClick={onReload}>
          {btnText}
        </div>
      )}
    </div>
  );
};
export default SafePage;
