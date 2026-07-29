package cn.caijiajia.user.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.common.req.UpdateUserPushSwitchReq;
import cn.caijiajia.user.common.resp.PushMessageManageConfigResp;
import cn.caijiajia.user.common.resp.UserPushSwitchResp;
import cn.caijiajia.user.service.push.UserPushService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * PushUserController
 *
 * @author huangchengkang
 * @date 2023/8/4 12:44
 */
@Slf4j
@RestController
public class UserPushController {
    @Autowired
    private UserPushService userService;

    @GetMapping(value = "/getUserPushSwitch")
    public UserPushSwitchResp getUserPushSwitch(@RequestParam("uid") String uid) {
        return userService.getUserPushSwitch(uid);
    }
    @GetMapping(value = "/getUserPushSwitchByType")
    public Boolean getUserPushSwitchByType(@RequestParam("uid") String uid, @RequestParam("type") String type) {
        return userService.getUserPushSwitch(uid, type);
    }
    @PostMapping(value = "/updateUserPushSwitch")
    public void updateUserPushSwitch(@Valid @RequestBody UpdateUserPushSwitchReq req) {
        userService.saveOrUpdateUserPushSwitch(req);
    }
    @PostMapping(value = "/batchUpdateUserPushSwitch")
    public void batchUpdateUserPushSwitch(@Valid @RequestBody List<UpdateUserPushSwitchReq> reqs) {
        for (UpdateUserPushSwitchReq req : reqs) {
            userService.saveOrUpdateUserPushSwitch(req);
        }
    }
    @GetMapping(value = "/getPushMessageManageConfig")
    public PushMessageManageConfigResp getPushMessageManageConfig(@RequestParam(value = "uid", required = false) String uid) {
        if (StringUtils.isBlank(uid)){
            uid = ParameterThreadLocal.getUid();
        }
        return userService.getPushMessageManageConfig(uid);
    }
}
