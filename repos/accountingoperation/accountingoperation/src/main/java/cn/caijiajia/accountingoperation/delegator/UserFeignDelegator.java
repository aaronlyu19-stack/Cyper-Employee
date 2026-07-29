package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.user.common.resp.UserVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "user", path = "/user")
public interface UserFeignDelegator {
    @GetMapping(value = "/getUserInfoByMobileWithAllStatus")
    UserVo getUserInfoByMobileWithAllStatus(@RequestParam("mobile") String mobile);
}
