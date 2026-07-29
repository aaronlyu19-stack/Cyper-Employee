package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户信息「personas」
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherCustomerInfoFromPersonasImpl implements IBizCacheService<String, CustomerInfoRes> {

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Override
    public CustomerInfoRes fetch(String uid) {
        CustomerInfoReq req = CustomerInfoReq.builder()
                .uid(uid)
                .build();
        CustomerInfoRes customerInfo;
        if (GrayUtil.inGray(uid)) {
            customerInfo = customerFeignClientProxy.queryCustomerInfo(req);
        } else {
            customerInfo = personasFeignClient.queryCustomerInfo(req);
        }
        return customerInfo;
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.CUSTOMER_INFO_FROM_PERSONAS;
    }
}
