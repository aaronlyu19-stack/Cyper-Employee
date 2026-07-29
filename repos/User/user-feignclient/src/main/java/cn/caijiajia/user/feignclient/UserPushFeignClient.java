package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.req.UpdateUserPushSwitchReq;
import cn.caijiajia.user.common.resp.PushMessageManageConfigResp;
import cn.caijiajia.user.common.resp.UserPushSwitchResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * UserPushFeignClient
 *
 * @author huangchengkang
 * @see 2025/3/24 11:39
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface UserPushFeignClient {
    @GetMapping(value = "/getUserPushSwitch")
    UserPushSwitchResp getUserPushSwitch(@RequestParam("uid") String uid);
    @GetMapping(value = "/getUserPushSwitchByType")
    Boolean getUserPushSwitch(@RequestParam("uid") String uid, @RequestParam("type") String type);
    @PostMapping(value = "/updateUserPushSwitch")
    void updateUserPushSwitch(@Valid @RequestBody UpdateUserPushSwitchReq req);
    @GetMapping(value = "/getPushMessageManageConfig")
    PushMessageManageConfigResp getPushMessageManageConfig(@RequestParam(value = "uid") String uid);

}
