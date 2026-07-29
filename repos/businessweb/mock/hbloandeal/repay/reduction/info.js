// 接口文档：http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
import { mock } from 'mockjs';

export default {
  '/apimock/hbloandeal/repay/reduction/info': (_req, res) => {
    res.json(
      mock({
        // 'jumpStep|1': [
        //   'SIGNED_REDUCTION', // 已签署赋强公正减免协议页
        //   'SIGN_REDUCTION_FAILED', // 签署赋强公正减免协议失败页
        //   'SIGNING_REDUCTION', // 签署赋强公正减免协议中间页
        //   'LINK_TIMEOUT', // 短链已经超时
        //   'NOT_REDUCTION_LOGIN', // 登录非减免用户
        //   'SHOW_REDUCTION_INFO', // 展示减免信息
        // ],
        jumpStep: 'SHOW_REDUCTION_INFO',
        reductionPageBo: {
          imageUrl: '',
          promptContent: '@cword(4, 10)',
          btntext: '',
        },
        'orderBoList|1-10': [
          {
            text: '@cword(2, 10)',
            orderNo: '@id',
          },
        ],
        'contractCodeList|1-5': ['@id'],
      }),
    );
  },
};
