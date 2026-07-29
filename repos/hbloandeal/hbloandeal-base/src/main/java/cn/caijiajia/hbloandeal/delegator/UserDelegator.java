package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.user.common.req.VerifySessionReq;
import cn.caijiajia.user.common.resp.UserBasic;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Created by zhangzhiwei on 17/2/14.
 */
@FeignClient(name = "user", path = "/user")
public interface UserDelegator {

    @GetMapping("/getUserInfo")
    User getUserInfo(@RequestParam("uid") String uid);

    @PostMapping("/verifySession")
    void verifySession(@RequestBody Map<String, String> param);


    @GetMapping("/users/mobile/{mobile}")
    boolean mobileExist(@PathVariable("mobile") String mobile);

    @GetMapping("/users/{uid}")
    UserBasic getUserBasic(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken);

    @PostMapping("/verifySession")
    void verifySession(@RequestBody VerifySessionReq req);
}
