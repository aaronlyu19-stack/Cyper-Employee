package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customeroperation.common.resp.CustomerInfoMaskResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 客户中心客户视图相关feign client
 *
 * @author 付晓飞
 * @date 2025/3/20 16:56
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.VIEW_URL)
public interface CustomerViewFeignClient {

    /**
     * 查询客户脱敏信息。
     *
     * @param uid             用户UID，可选查询条件。
     * @param loginMobile     登录手机号，可选查询条件。
     * @param customerNo      客户编号，可选查询条件。
     * @param certificateNo   证件号码，可选查询条件。
     * @param certificateType 证件类型，可选查询条件，默认为身份证。
     * @return 返回查询到的客户脱敏信息
     */
    @GetMapping("/customer/mask")
    ResponseData<CustomerInfoMaskResp> queryCustomerInfoMask(@RequestParam(required = false, value = "uid") String uid,
                                                             @RequestParam(required = false, value = "loginMobile") String loginMobile,
                                                             @RequestParam(required = false, value = "customerNo") String customerNo,
                                                             @RequestParam(required = false, value = "certificateNo") String certificateNo,
                                                             @RequestParam(required = false, value = "certificateType", defaultValue = "身份证") String certificateType);

}
