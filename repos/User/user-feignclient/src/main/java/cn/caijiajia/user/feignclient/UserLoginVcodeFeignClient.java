package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.req.VerifyVcodeReq;
import cn.caijiajia.user.common.resp.OTPResp;
import cn.caijiajia.user.common.resp.VcodeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 登陆流程动码
 * @author luzhenyu
 * @date 2020/02/13
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface UserLoginVcodeFeignClient {

    /**
     * 获取动码接口
     * @param mobile
     * @param smsType
     * @param type
     * @return
     */
    @RequestMapping(value = "/vcode/{type}", method = RequestMethod.GET)
    VcodeResp requestVcodeV1Get(@RequestParam("mobile") String mobile, @RequestParam("smsType") String smsType, @PathVariable("type") String type);

    /**
     * 验证动码接口
     * @param req
     * @return
     */
    @RequestMapping(value = "/verifyVcode", method = RequestMethod.POST)
    OTPResp verifyVcode(@RequestBody VerifyVcodeReq req);
}
