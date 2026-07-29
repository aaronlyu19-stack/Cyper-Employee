package cn.caijiajia.user.feignclient.xd;


import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.xd.XdUserInfoResp;
import cn.caijiajia.user.common.xd.XdUserSmsRecordQueryReq;
import cn.caijiajia.user.common.xd.XdUserSmsRecordResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * XdUserFeignClient
 */
@FeignClient(value = "xduser", path = "/xduser")
public interface XdUserFeignClient {

    /**
     * queryUserSmsRecords
     * @param uid uid
     * @param req req
     * @return return
     */
    @GetMapping("/xd/users/{uid}/sms-records")
    PagingResp<XdUserSmsRecordResp> queryUserSmsRecords(@PathVariable("uid") String uid, @SpringQueryMap XdUserSmsRecordQueryReq req);

    /**
     * userInfo
     * @param uid uid
     * @return XdUserInfoResp
     */
    @GetMapping("/xd/users/{uid}/info")
    XdUserInfoResp userInfo(@PathVariable("uid") String uid);
}
