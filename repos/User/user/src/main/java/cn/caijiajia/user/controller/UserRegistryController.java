package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.BatchQueryUserRegistryReq;
import cn.caijiajia.user.common.req.QueryUserRegistryReq;
import cn.caijiajia.user.common.req.UserRegistryReq;
import cn.caijiajia.user.common.resp.CustomerInfoResp;
import cn.caijiajia.user.common.resp.UserRegistryInfoResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.feignDelegate.PersonasFeignDelegator;
import cn.caijiajia.user.service.UserRegistryCheckService;
import cn.caijiajia.user.service.UserRegistryService;
import cn.caijiajia.user.utils.StatusAvailableUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 用户全量注册相关controller（从personas迁过来的）
 * @author : zds
 * @date : 2024/6/19 20:18
 */
@RestController
@Slf4j
public class UserRegistryController {

	@Autowired
	private UserRegistryService userRegistryService;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private PersonasFeignDelegator personasFeignDelegator;

	@Autowired
	private UserRegistryCheckService userRegistryCheckService;

	@Autowired
	private Configs configs;

	/**
	 * 根据uid获取用户注册信息
	 * @param uid uid
	 * @return 用户注册信息
	 */
	@GetMapping("/getUserRegistry")
	public UserRegistryResp getUserRegistry(@RequestParam("uid") String uid) {
		if (Objects.equals(switchConfig.getQueryCustomerFromUserRegistry(), 1)) {
			//走新逻辑（生产最终应该走这里）
			return userRegistryService.getUserRegistry(uid);
		}else{
			// 走老逻辑（默认）
			return userRegistryCheckService.queryByUid(uid);
		}
	}

	/**
	 * 根据手机号获取用户注册信息
	 * @param mobile 手机号
	 * @return 用户注册信息
	 */
	@GetMapping("/getUserRegistryByMobile")
	public UserRegistryResp getUserRegistryByMobile(@RequestParam("mobile") String mobile) {
		if (Objects.equals(switchConfig.getQueryCustomerFromUserRegistry(), 1)) {
			//走新逻辑（生产最终应该走这里）
			return userRegistryService.getUserRegistryByMobile(mobile);
		}else{
			// 走老逻辑（默认）
			return userRegistryCheckService.getUserRegistryByMobile(mobile);
		}
	}

	/**
	 * 根据uid、手机号查询用户信息（保持和老接口的逻辑一致）
	 * @param queryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	@PostMapping("queryUserRegistry")
	public UserRegistryResp queryUserRegistry(@RequestBody QueryUserRegistryReq queryUserRegistryReq) {
		if (Objects.equals(switchConfig.getQueryCustomerFromUserRegistry(), 1)) {
			//走新逻辑（生产最终应该走这里）
			return userRegistryService.queryUserRegistry(queryUserRegistryReq);
		}else{
		    // 走老逻辑（默认）
			return userRegistryCheckService.queryUserRegistry(queryUserRegistryReq);
		}
	}


	/**
	 * 根据uid、手机号批量查询用户信息（保持和老接口的逻辑一致）
	 * @param batchQueryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	@PostMapping("queryUserRegistryList")
	public List<UserRegistryResp> queryUserRegistryList(@RequestBody BatchQueryUserRegistryReq batchQueryUserRegistryReq) {
		if (Objects.equals(switchConfig.getQueryCustomerFromUserRegistry(), 1)) {
			//走新逻辑（生产最终应该走这里）
			return userRegistryService.queryUserRegistryList(batchQueryUserRegistryReq);
		}else{
			// 走老逻辑（默认）
			return userRegistryCheckService.queryUserRegistryList(batchQueryUserRegistryReq);
		}
	}


	/**
	 * 用户注册
	 * @param userRegistryReq 请求体
	 * @return 响应
	 */
	@PostMapping("/userRegistry")
	public UserRegistryResp userRegistry(@RequestBody @Valid UserRegistryReq userRegistryReq) {

		if (Objects.equals(switchConfig.getQueryBeforeRegister(), 1)) {
			// 理论上这里不用开，因为在userRegistryService.userRegistry方法中已经做了这个动作。
			// 将这段逻辑提前，主要是为了支持personas.user下线逻辑可以回滚，否则会导致数据混乱。
			log.info("走的queryBeforeRegister");
			UserRegistryResp userRegistryByMobile = userRegistryService.getUserRegistryByMobile(userRegistryReq.getMobile());
			if (userRegistryByMobile != null) {
				return userRegistryByMobile;
			}
		}

		String uid = null;
		Date createdAt = null;
		// 双写到personas
		CustomerInfoResp personasResp = doubleWriterToPersonas(userRegistryReq.getMobile());
		if (personasResp != null) {
			uid = personasResp.getUid();
			createdAt = personasResp.getCreatedAt();
		}

		UserRegistryResp userResp = userRegistryService.userRegistry(userRegistryReq.getMobile(), uid, createdAt, userRegistryReq.getTraceBo());

		// 返回personas的结果还是user的结果？
		if (personasResp != null && Objects.equals(switchConfig.getUserRegistryReturnPersonasUser(), 1)) {
			log.info("返回personas表中的数据");
			// 数据对比
			userRegistryCheckService.userCheck(personasResp, userResp);
			// 组装参数
			UserRegistryResp userRegistryResp = new UserRegistryResp();
			userRegistryResp.setMobile(personasResp.getMobile());
			userRegistryResp.setUid(personasResp.getUid());
			userRegistryResp.setMobileMd5(DigestUtils.md5Hex(personasResp.getMobile()));
			userRegistryResp.setStatus(personasResp.getStatus());
			userRegistryResp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(personasResp.getStatus()));
			userRegistryResp.setCreatedAt(personasResp.getCreatedAt());
			return userRegistryResp;
		}else{
			log.info("返回user_registry表中的数据");
			if (userResp != null) {
				userResp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userResp.getStatus()));
			}
			return userResp;
		}
	}

	/**
	 * 双写到personas
	 * @param mobile 手机号
	 */
	private CustomerInfoResp doubleWriterToPersonas(String mobile) {
		List<String> mobileEndWith = configs.getMobileEndWith();
		if (mobileEndWith.isEmpty()) {
			// 调用personas接口。
			log.info("mobileEndWith 为空，{}，双写", mobile);
			return personasFeignDelegator.registerNotWriterToUser(mobile);
		}else{
			for (String s : mobileEndWith) {
				if (mobile.endsWith(s)) {
					// 命中灰度。
					log.info("命中灰度，关闭双写，返回空，{}", mobile);
					return null;
				}
			}
			log.info("未命中灰度，双写，{}", mobile);
			return personasFeignDelegator.registerNotWriterToUser(mobile);
		}
	}

	/**
	 * 根据手机号查询用户注册表中的所有信息
	 * @param mobile 手机号
	 * @return 用户注册信息列表
	 */
	@GetMapping("/getAllUserRegistryByMobile")
	public List<UserRegistryInfoResp> getAllUserRegistryByMobile(@RequestParam("mobile") String mobile) {
		return userRegistryService.getAllUserRegistryByMobile(mobile);
	}

}
