package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author lizhenjie
 * @desc Personas feign 调用
 * @date 2019-10-15 16:17
 */
@Service
public class PersonasClient {

    @Autowired
    private PersonasFeignClient personasFeignClient;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    public UserApplyInfoResp getUserApplyInfoByUid(String uid) {
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(uid).build();
        List<UserApplyInfoResp> userApplyInfoRespList;
        if(checkGrayUid(uid)){
            userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);
        }else {
            userApplyInfoRespList = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
        }

        return CollectionUtils.isEmpty(userApplyInfoRespList) ? null : userApplyInfoRespList.get(0);
    }

    public CustomerInfoRes getCustomerInfoByUid(String uid) {
        if(checkGrayUid(uid)){
             return customerFeignClientProxy.queryCustomerInfo(CustomerInfoReq.builder().uid(uid).build());
        }
        return personasFeignClient.queryCustomerInfo(CustomerInfoReq.builder().uid(uid).build());
    }


    /**
     * 校验是否灰度走客户中心
     * @param uid 用户标识
     * @return 是否走客户中心
     */
    private boolean checkGrayUid(String uid){
        Map<String, List<String>> grayCustomercenterUidConfigMap = grayApiConfigs.getGrayCustomercenterUidConfigMap();
        if(MapUtils.isEmpty(grayCustomercenterUidConfigMap)){
            return false;
        }

        List<String> uidList = grayCustomercenterUidConfigMap.get(CommonConst.PERSONAS);
        if(CollectionUtils.isEmpty(uidList)){
            return false;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }

}
