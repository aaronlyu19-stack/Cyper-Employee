package cn.caijiajia.channelcore.integration.http.feign.vcode;

import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import cn.caijiajia.vcode.feignclient.VcodeFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 调用Payment应用相关接口委托类
 *
 * @author wangtaotao
 */
@Component("channelVcodeDelegator")
public class VcodeDelegator extends BaseDelegator {

    @Autowired
    private VcodeFeignClient vcodeFeignClient;

    /**
     * 发送动码
     * @param sendVCodeReq
     * @return
     */
    public Map<String, Object> sendVCode(SendVCodeReq sendVCodeReq) {
        return super.delegator(sendVCodeReq, vcodeFeignClient::sendVCode);
    }

    /**
     * 验证动码
     * @param verifyVCodeReq
     */
    public void verifyVCode(VerifyVCodeReq verifyVCodeReq) {
        super.delegator(verifyVCodeReq, vcodeFeignClient::verifyVCode);
    }

}