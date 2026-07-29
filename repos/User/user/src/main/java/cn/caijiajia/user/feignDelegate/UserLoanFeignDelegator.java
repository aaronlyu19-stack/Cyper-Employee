package cn.caijiajia.user.feignDelegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * @author zhangjiwei
 * @date 2019/8/1
 */
@FeignClient(value = "userloan", path = "/userloan")
public interface UserLoanFeignDelegator {

    @RequestMapping(value = "/users/createLatteUser", method = RequestMethod.POST)
    void createLatteUser(@RequestBody Map<String, Object> params);

    @RequestMapping(value = "/users/latteLogin", method = RequestMethod.POST)
    void latteLogin(@RequestBody Map<String, Object> parms);
}
