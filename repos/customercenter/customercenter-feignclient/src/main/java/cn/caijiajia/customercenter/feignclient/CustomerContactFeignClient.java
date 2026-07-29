package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author weiguangshuai
 * @date 2024/10/17
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerContactFeignClient {
    /**
     * 查询客户联系人列表
     *
     * @param uid          用户uid
     * @param channel      渠道，非必填
     * @param queryHistory 是否查询历史数据
     * @return 联系人列表
     */
    @GetMapping("/customer/contact")
    ResponseData<List<CustomerContactDto>> queryContactInfo(@RequestParam(value = "uid") String uid,
                                                            @RequestParam(value = "channel", required = false) String channel,
                                                            @RequestParam(value = "queryHistory", defaultValue = "false") boolean queryHistory);

    /**
     * 查询用户最新进件地址
     *
     * @param uid 用户uid
     * @return 用户最新进件地址
     */
    @GetMapping("/customer/lastApplyAddress")
    ResponseData<CustomerAddressDto> lastLBSAddress(@RequestParam(value = "uid") String uid);
}
