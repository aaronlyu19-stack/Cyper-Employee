package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @description: 额度接口-代理service
 * @author: xiajiyun
 * @createDate: 2022-07-08 3:58 下午
 */
@Service
public class CreditAccountFeignClientProxy {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    /**
     * 额度账户查询v1
     * @param uid
     * @param businessTypes 业务类型列表
     * @return
     */
    public List<GetLimitResp> queryListLimitByUidAndBusinessTypes(String uid, List<String> businessTypes){
        GetLimitReq req = GetLimitReq.builder()
                .uid(uid)
                .businessTypes(businessTypes)
                .build();
        return creditAccountFeignClient.listLimitsV1(req);
    }

    /**
     * 额度账户查询
     * @param uids
     * @return
     */
    public List<GetLimitResp> getAccounLimits(Set<String> uids) {
        List<GetLimitResp> getLimitResps = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(uids)) {
            uids.forEach(uid -> getLimitResps.addAll(queryListLimitByUidAndBusinessTypes(uid, null)));
        }
        return getLimitResps;
    }

}
