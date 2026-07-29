package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.user.configuration.SwitchConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 customerDelegator
 */
@Component
@Slf4j
public class CustomerDelegator {

	@Autowired
	private PersonasFeignClient personasFeignClient;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private CustomerFeignClientProxy customerFeignClientProxy;

	/**
	 * 获取客户信息
	 * @param userApplyInfoReq userApplyInfoReq
	 * @return return
	 */
	public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq userApplyInfoReq) {
		List<UserApplyInfoResp> userApplyInfo;
		if (Objects.equals(switchConfig.getReadCustomer(), 1)) {
			userApplyInfo = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);
			log.info("getUserApplyInfo调用新客户中心：{}", userApplyInfo);
		} else {
			userApplyInfo = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
			log.info("getUserApplyInfo调用老客户中心：{}", userApplyInfo);
		}
		return userApplyInfo;
	}


}
