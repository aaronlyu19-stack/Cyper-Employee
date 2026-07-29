package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.loan.common.req.loan.CustomerResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Created by zengxiaojie on 2019/08/06.
 */
@FeignClient(value = "loan", path = "/loan")
public interface CustomerDelegator {

    /**
     * 根据uid获取客户信息
     * @param uid uid
     * @return 客户信息
     */
    @GetMapping("/customers/{uid}")
    CustomerResp getCustomerByUid(@PathVariable("uid") String uid);

}
