import './style.less';

import { FACE_SCENE_LIST } from '../../constant';
import { faceBackground, faceTipsIcon } from '../../images';

const prefixCls = 'repayment-face-picture-container';

const HEAD_TIPS = {
  [FACE_SCENE_LIST.REPAYMENT]:
    '检测到您有订单信息，为保证用户信息安全，需要对您的身份进行核验，核验通过后，您可继续查账还款',
  [FACE_SCENE_LIST.PROTOCOL_LOOK]:
    '为保证用户信息安全，需要对您的身份进行核验，核验通过后，您可继续查询相关协议',
};

const FacePicture = (props) => {
  const { faceTips: headTipsText = '', scene } = props || {};

  const defaultHeadTipsText = HEAD_TIPS[scene] || '';
  return (
    <div className={prefixCls}>
      {/* 提示文字区域 */}
      <div className={`${prefixCls}_tips_area`}>
        <div className={`${prefixCls}_tips_icon`}>
          <img src={faceTipsIcon} />
        </div>
        <div className={`${prefixCls}_tips`}>
          {headTipsText || defaultHeadTipsText}
        </div>
      </div>
      {/* 图片区域 */}
      <div className={`${prefixCls}_pic`}>
        <img src={faceBackground} />
      </div>
    </div>
  );
};

export default FacePicture;
