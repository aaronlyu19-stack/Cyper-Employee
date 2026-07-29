import ShuheAPI from '@shuhejs/shuheapi';

import styles from './index.less';

interface Props {
  contractStatus:
    | 'SIGNED_REDUCTION' // 已签署赋强公正减免协议页
    | 'SIGN_REDUCTION_FAILED' // 签署赋强公正减免协议失败页
    | 'SIGNING_REDUCTION'; // 签署赋强公正减免协议中间页
  hint: string;
}

const StatusView = ({ contractStatus, hint }: Props) => {
  const goHomePage = () => {
    ShuheAPI.openUrl('weapp://pages/home-page/index', {
      replace: true,
    });
  };

  return (
    <div className={styles['status-view']}>
      <div
        className={`${styles.bg} ${
          contractStatus === 'SIGN_REDUCTION_FAILED'
            ? styles.fail
            : styles.success
        }`}
      />
      <div className={styles.hint}>{hint}</div>
      <div className={styles.btn} onClick={goHomePage}>
        返回首页
      </div>
    </div>
  );
};

export default StatusView;
