import { noRecordIcon } from '../../../img';
import styles from './index.less';

const NoBill = (props) => {
  const { desc, btnName, onBtnClick } = props;

  return (
    <div className={styles.noBillBox}>
      <div className={styles.imgBox}>
        <img className={styles.img} src={noRecordIcon} />
      </div>
      {Boolean(desc) && <div className={styles.textBox}>{desc}</div>}
      {Boolean(btnName) && (
        <div className={styles.buttonBox}>
          <div className={styles.button} onClick={onBtnClick}>
            {btnName}
          </div>
        </div>
      )}
    </div>
  );
};

export default NoBill;
