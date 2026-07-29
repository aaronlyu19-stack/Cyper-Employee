package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/30 19:08
 */
@Service
public class PersonasClient {

    @Autowired
    private PersonasFeignClient personasFeignClient;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private PaymentEngineConfigFunctions paymentEngineConfigFunctions;

    public UserApplyInfoResp getUserApplyInfoByUid(String uid) {
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(uid).build();
        List<UserApplyInfoResp> userApplyInfoRespList;
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.PERSONAS_GRAY_CC,uid)){
            userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);
        }else {
            userApplyInfoRespList = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
        }
        return CollectionUtils.isEmpty(userApplyInfoRespList) ? null : userApplyInfoRespList.get(0);
    }

}
