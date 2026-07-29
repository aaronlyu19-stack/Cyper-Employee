package cn.caijiajia.customercenter.customer.feignclient;

import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 功能描述：客户中心使用用户中心接口，支付多主体调用
 *
 * @author 刘豪
 * @date 2024/9/18 16:14
 */
@FeignClient(value = "${feign.user.name:user}",path = "/${feign.user.name:user}")
public interface UserFeignForCustomerCenterClient {

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param uid 用户id
     */
    @GetMapping({"/getUserRegistryForXD"})
    UserRegistryResp getUserRegistry(@RequestParam("uid") String uid);

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param mobile 手机号
     */
    @RequestMapping(value = "/getUserRegistryByMobileForXD", method = RequestMethod.GET)
    UserVo getUserInfoByMobile(@RequestParam("mobile") String mobile);
}
