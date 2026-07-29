package cn.caijiajia.user.feignclient.zhx;


import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordQueryReq;
import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.zhx.ZhxUserInfoResp;
import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

@FeignClient(value = "zhxuser", path = "/zhxuser")
public interface ZhxUserFeignClient {

    @GetMapping("/zhx/users/{uid}/sms-records")
    PagingResp<ZhxUserSmsRecordResp> queryUserSmsRecords(@PathVariable("uid") String uid, @SpringQueryMap ZhxUserSmsRecordQueryReq req);

    @GetMapping("/zhx/users/{uid}/info")
    ZhxUserInfoResp userInfo(@PathVariable("uid") String uid);
}
