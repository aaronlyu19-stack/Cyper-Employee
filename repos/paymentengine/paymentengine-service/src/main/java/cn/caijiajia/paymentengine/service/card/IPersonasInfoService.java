package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.personas.common.resp.UserApplyInfoResp;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/13 14:30
 */
public interface IPersonasInfoService {

    UserApplyInfoResp getUserApplyInfoByUid(String uid);
}
