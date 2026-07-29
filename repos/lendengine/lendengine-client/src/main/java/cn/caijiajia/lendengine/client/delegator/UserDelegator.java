package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.user.common.resp.GetAppChannelResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Created by zengxiaojie on 2019/08/01.
 */
@FeignClient(value = "user", path = "/user")
public interface UserDelegator {

    @GetMapping("/v2/appChannel")
    GetAppChannelResp getAppChannel(@RequestParam("uid") String uid, @RequestParam("cjjId") String cjjId);

}
