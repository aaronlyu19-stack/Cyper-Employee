package cn.caijiajia.user.feignclient;


import cn.caijiajia.user.common.req.ChangeMobileReqForXd;
import cn.caijiajia.user.common.req.CloseReqForXd;
import cn.caijiajia.user.common.req.UserRegistryForXdReq;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * 专门给小贷用的，主营不要调用
 */
@FeignClient(value = "${feign.user.name:xduser}", path =  "/" +"${feign.user.name:xduser}")
public interface UserForXdFeignClient {

    /**
     * 根据uid获取用户注册信息（小贷专用）
     * @param uid uid
     * @return 用户注册信息
     */
    @GetMapping("/getUserRegistryForXD")
    UserRegistryResp getUserRegistry(@RequestParam("uid") String uid);

    /**
     * 根据手机号获取用户注册信息（小贷专用）
     * @param mobile 手机号
     * @return 用户注册信息
     */
    @GetMapping("/getUserRegistryByMobileForXD")
    UserRegistryResp getUserRegistryByMobileForXD(@RequestParam("mobile") String mobile);

    /**
     * 小贷需要指定uid的用户注册。
     * 如果数据库中存在对应的uid或手机号且不匹配，会抛出异常。
     * @param userRegistryForXdReq 请求体
     * @return 响应
     */
    @PostMapping("/userRegistryForXD")
    UserRegistryResp userRegistryForXD(@RequestBody @Valid UserRegistryForXdReq userRegistryForXdReq);

    /**
     * 小贷修改手机号
     * @param changeMobileReqForXd changeMobileReqForXd
     */
    @PostMapping("/changeMobileForXd")
    void changeMobileForXd(@RequestBody @Valid ChangeMobileReqForXd changeMobileReqForXd);


    /**
     * 小贷注销
     * @param closeReqForXd closeReqForXd
     */
    @PostMapping("/closeForXd")
    void closeForXd(@RequestBody @Valid CloseReqForXd closeReqForXd);
}
