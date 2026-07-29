import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';

import styles from './style.less';

function Guide(props) {
  /**
   * guideInfo 来自服务端  优先级 1
   * customerGuideInfo 来自前端配置  优先级 2
   */
  const { guideInfo, customerGuideInfo } = props;
  const { repayResultRedirectUrl, repayResultImageUrl } =
    guideInfo?.repayResultImageUrl ? guideInfo : customerGuideInfo || {};

  const buttonClick = () => {
    !!repayResultRedirectUrl && ShuheAPI.openUrl(repayResultRedirectUrl);
  };

  // 校验图片链接是否存在, 不存在则不渲染组件
  if (!repayResultImageUrl) return null;

  return (
    <div className={styles.repaymentResultGuide} onClick={buttonClick}>
      <img
        className={styles.repaymentResultGuideImg}
        src={repayResultImageUrl}
      />
    </div>
  );
}

Guide.propTypes = {
  guideInfo: {
    repayResultRedirectUrl: PropTypes.string,
    repayResultImageUrl: PropTypes.string,
  },
  customerGuideInfo: {
    repayResultRedirectUrl: PropTypes.string,
    repayResultImageUrl: PropTypes.string,
  },
};

Guide.defaultProps = {
  guideInfo: undefined,
  customerGuideInfo: {},
};

export default Guide;
