export const VIEW_MAP = {
  NOT_NEGOTIATE_LOGIN: 'NOT_NEGOTIATE_LOGIN', // 登录非协商还款用户
  LINK_TIMEOUT: 'LINK_TIMEOUT', // 未签署,短链已经超时
  NEGOTIATE_INFO: 'NEGOTIATE_INFO', // 未签署,展示展期信息
  FACE_FAIL: 'FACE_FAIL', // 人脸失败视图,该状态视图前端自己判断
  SIGNED_NOTARY: 'SIGNED_NOTARY', // 已签署,已提交赋强公正
  NOT_SIGN_NOTARY: 'NOT_SIGN_NOTARY', // 未签署赋强公正,未提交或提交后审核中
  SIGN_NOTARY_FAILED: 'SIGN_NOTARY_FAILED', // 已签署,赋强公正失败页
};
