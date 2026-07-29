package cn.caijiajia.payment.client.feign.personas;

import cn.caijiajia.payment.client.wrapper.personas.UserInfoReq;
import cn.caijiajia.payment.client.wrapper.personas.UserInfoResp;

import java.util.List;

/**
 * personas feign client
 */
public interface IPersonasClient {

    /**
     * 用户信息
     *
     * @param userInfoReq
     * @return
     */
    List<UserInfoResp> getUserApplyInfo(UserInfoReq userInfoReq);

}
