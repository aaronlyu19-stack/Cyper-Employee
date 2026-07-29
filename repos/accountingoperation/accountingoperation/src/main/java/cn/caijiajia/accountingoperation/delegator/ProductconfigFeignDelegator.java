package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgReq;
import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "productconfig", path = "/productconfig")
public interface ProductconfigFeignDelegator {
    @PostMapping(value = "/standardMessage")
    ConvertToSafetyMsgResp getStandardSpeech(@RequestBody ConvertToSafetyMsgReq convertToSafetyMsgReq);

}
