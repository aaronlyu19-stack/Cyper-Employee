package cn.caijiajia.user.service;

import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.user.common.req.BatchQueryUserRegistryReq;
import cn.caijiajia.user.common.req.QueryUserRegistryReq;
import cn.caijiajia.user.common.resp.CustomerInfoResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.configuration.SwitchConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2024/7/8 15:08
 */
@Service
@Slf4j
public class UserRegistryCheckService {

	@Autowired
	private PersonasFeignClient personasFeignClient;
	@Autowired
	private UserRegistryService userRegistryService;
	@Autowired
	private SwitchConfig switchConfig;


	/**
	 * 根据手机号查询一个正常状态的用户信息。
	 * @param mobile mobile
	 * @return UserRegistryResp
	 */
	public UserRegistryResp getUserRegistryByMobile(String mobile) {
		CustomerInfoReq customerInfoReq = new CustomerInfoReq();
		customerInfoReq.setMobile(mobile);
		customerInfoReq.setQueryAllStatus(false);
		CustomerInfoRes customerInfoRes = personasFeignClient.queryCustomerInfo(customerInfoReq);

		queryByMobileCheck(customerInfoRes, mobile);

		return convert(customerInfoRes);
	}

	private UserRegistryResp convert(CustomerInfoRes personasRes) {
		if (personasRes == null) {
			return null;
		}
		UserRegistryResp resp = new UserRegistryResp();
		resp.setMobile(personasRes.getMobile());
		resp.setUid(personasRes.getUid());
		resp.setMobileMd5(DigestUtils.md5Hex(personasRes.getMobile()));
		resp.setStatus(personasRes.getStatus());
		resp.setCreatedAt(personasRes.getCreatedAt());
		resp.setUpdatedAt(personasRes.getUpdatedAt());
		return resp;
	}

	private void queryByMobileCheck(CustomerInfoRes personasRes, String mobile) {
		if (Objects.equals(switchConfig.getUserQueryRegistryKongPaoCheck(), 1)) {
			try {
				UserRegistryResp userResp = userRegistryService.getUserRegistryByMobile(mobile);

				CustomerInfoResp personasResp = null;
				if (personasRes != null) {
					personasResp = new CustomerInfoResp();
					BeanUtils.copyProperties(personasRes, personasResp);
				}
				userCheck(personasResp, userResp);
			} catch (Exception e) {
				log.info("空跑失败", e);
			}
		}
	}


	/**
	 * 根据uid查询所有状态的假注册。
	 * @param uid uid
	 * @return UserRegistryResp
	 */
	public UserRegistryResp queryByUid(String uid) {
		CustomerInfoReq customerInfoReq = new CustomerInfoReq();
		customerInfoReq.setUid(uid);
		customerInfoReq.setQueryAllStatus(true);
		CustomerInfoRes customerInfoRes = personasFeignClient.queryCustomerInfo(customerInfoReq);

		// 空跑校验
		queryByUidCheck(customerInfoRes, uid);

		return convert(customerInfoRes);
	}

	private void queryByUidCheck(CustomerInfoRes personasRes, String uid) {
		if (Objects.equals(switchConfig.getUserQueryRegistryKongPaoCheck(), 1)) {
			try {
				UserRegistryResp userResp = userRegistryService.getUserRegistry(uid);

				CustomerInfoResp personasResp = null;
				if (personasRes != null) {
					personasResp = new CustomerInfoResp();
					BeanUtils.copyProperties(personasRes, personasResp);
				}
				userCheck(personasResp, userResp);
			} catch (Exception e) {
				log.info("queryByUid 空跑失败", e);
			}
		}
	}

	/**
	 * 根据uid、手机号查询用户信息（查personas老接口）
	 * @param queryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	public UserRegistryResp queryUserRegistry(QueryUserRegistryReq queryUserRegistryReq) {
		CustomerInfoReq customerInfoReq = new CustomerInfoReq();
		customerInfoReq.setMobile(queryUserRegistryReq.getMobile());
		customerInfoReq.setUid(queryUserRegistryReq.getUid());
		customerInfoReq.setQueryAllStatus(queryUserRegistryReq.isQueryAllStatus());
		CustomerInfoRes customerInfoRes = personasFeignClient.queryCustomerInfo(customerInfoReq);
		// 空跑校验
		checkUserRegistry(customerInfoRes, queryUserRegistryReq);

		return convert(customerInfoRes);
	}

	private void checkUserRegistry(CustomerInfoRes customerInfoRes, QueryUserRegistryReq queryUserRegistryReq) {
		if (Objects.equals(switchConfig.getUserQueryRegistryKongPaoCheck(), 1)) {
			try {
				UserRegistryResp userRegistryResp = userRegistryService.queryUserRegistry(queryUserRegistryReq);

				CustomerInfoResp personasResp = null;
				if (customerInfoRes != null) {
					personasResp = new CustomerInfoResp();
					BeanUtils.copyProperties(customerInfoRes, personasResp);
				}
				userCheck(personasResp, userRegistryResp);
			} catch (Exception e) {
				log.info("queryCustomerInfo空跑失败", e);
			}
		}
	}

	private void checkUserRegistryList(List<CustomerInfoRes> customerInfoRes, BatchQueryUserRegistryReq batchQueryUserRegistryReq) {
		if (Objects.equals(switchConfig.getUserQueryRegistryKongPaoCheck(), 1)) {
			try {
				List<UserRegistryResp> userRegistryResps = userRegistryService.queryUserRegistryList(batchQueryUserRegistryReq);

				if (customerInfoRes.isEmpty() && !userRegistryResps.isEmpty()) {
					log.info("queryCustomerInfoList空跑失败，customerInfoRes为空，userRegistryResps不为空");
				}
				if (!customerInfoRes.isEmpty() && userRegistryResps.isEmpty()) {
					log.info("queryCustomerInfoList空跑失败，customerInfoRes不为空，userRegistryResps为空");
				}
				if (!customerInfoRes.isEmpty() && !userRegistryResps.isEmpty()) {
					List<UserRegistryResp> personasList = customerInfoRes.stream().map(cir -> {
						UserRegistryResp resp = new UserRegistryResp();
						resp.setMobile(cir.getMobile());
						resp.setUid(cir.getUid());
						resp.setStatus(cir.getStatus());
						resp.setCreatedAt(cir.getCreatedAt());
						return resp;
					}).sorted(Comparator.comparing(UserRegistryResp::getUid)).collect(Collectors.toList());

					List<UserRegistryResp> userList = userRegistryResps.stream().map(urr -> {
						UserRegistryResp resp = new UserRegistryResp();
						resp.setMobile(urr.getMobile());
						resp.setUid(urr.getUid());
						resp.setStatus(urr.getStatus());
						resp.setCreatedAt(urr.getCreatedAt());
						return resp;
					}).sorted(Comparator.comparing(UserRegistryResp::getUid)).collect(Collectors.toList());
					if (personasList.hashCode() != userList.hashCode()) {
						log.info("queryCustomerInfoList空跑失败，customerInfoRes：{}，userRegistryResps：{}", customerInfoRes, userRegistryResps);
					}
				}
			} catch (Exception e) {
				log.info("queryCustomerInfoList空跑失败", e);
			}

		}
	}


	/**
	 * 根据uid、手机号批量查询用户信息（查personas老接口）
	 * @param batchQueryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	public List<UserRegistryResp> queryUserRegistryList(BatchQueryUserRegistryReq batchQueryUserRegistryReq) {
		CustomerInfoListReq customerInfoListReq = new CustomerInfoListReq();
		customerInfoListReq.setUids(batchQueryUserRegistryReq.getUids());
		customerInfoListReq.setMobiles(batchQueryUserRegistryReq.getMobiles());
		customerInfoListReq.setQueryAllStatus(batchQueryUserRegistryReq.isQueryAllStatus());
		List<CustomerInfoRes> customerInfoRes = personasFeignClient.queryCustomerInfoList(customerInfoListReq);

		checkUserRegistryList(customerInfoRes, batchQueryUserRegistryReq);

		if (customerInfoRes == null) {
			return null;
		}
		return customerInfoRes.stream().map(cir -> {
			UserRegistryResp resp = new UserRegistryResp();
			resp.setMobile(cir.getMobile());
			resp.setUid(cir.getUid());
			resp.setMobileMd5(DigestUtils.md5Hex(cir.getMobile()));
			resp.setStatus(cir.getStatus());
			resp.setCreatedAt(cir.getCreatedAt());
			resp.setUpdatedAt(cir.getUpdatedAt());
			return resp;
		}).collect(Collectors.toList());
	}

	/**
	 * personas返回的和user返回的空跑对比
	 * @param personasResp personasResp
	 * @param userResp userResp
	 */
	public void userCheck(CustomerInfoResp personasResp, UserRegistryResp userResp) {
		try {
			if (personasResp == null && userResp != null) {
				log.info("空跑失败，personasResp为空，userResp 不为空：{}", userResp);
			}
			if (userResp == null && personasResp != null) {
				log.info("空跑失败，userResp为空，personasResp 不为空：{}", personasResp);
			}
			if (personasResp != null && userResp != null) {
				UserRegistryResp personasRegistry = new UserRegistryResp();
				personasRegistry.setMobile(personasResp.getMobile());
				personasRegistry.setUid(personasResp.getUid());
				personasRegistry.setStatus(personasResp.getStatus());
				personasRegistry.setCreatedAt(personasResp.getCreatedAt());

				UserRegistryResp userRegistry = new UserRegistryResp();
				userRegistry.setMobile(userResp.getMobile());
				userRegistry.setUid(userResp.getUid());
				userRegistry.setStatus(userResp.getStatus());
				userRegistry.setCreatedAt(userResp.getCreatedAt());
				if (personasRegistry.hashCode() != userRegistry.hashCode()) {
					log.info("空跑失败，personasRegistry：{}，userRegistry：{}", personasRegistry, userRegistry);
				}
			}
		} catch (Exception e) {
			log.info("空跑异常", e);
		}

	}

}
