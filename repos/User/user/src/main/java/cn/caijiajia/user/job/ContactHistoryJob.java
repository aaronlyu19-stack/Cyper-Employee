package cn.caijiajia.user.job;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.personas.common.req.ContactSaveForm;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.UserTmp;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserTmpMapper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2022/1/12 上午 11:11
 */
@JobInfo(jobName = "contactHistoryJob")
@Slf4j
public class ContactHistoryJob extends AbstractJobConfigExecutor<UserTmp> {

	@Autowired
	private UserTmpMapper userTmpMapper;

	@Autowired
	private PersonasFeignClient personasFeignClient;

	@Autowired
	private CustomerContactFeignClientProxy customerContactFeignClientProxy;

	@Autowired
	private Configs configs;

	@Override
	protected List<UserTmp> getTasks(JobConfig jobConfig) {
		return userTmpMapper.selectByUpdatedAtLessThanEqual(jobConfig.getEndRangeValue(), jobConfig.getLimitCount());
	}

	@Override
	protected List<UserTmp> getShardingTasks(List<UserTmp> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(ut -> Math.abs(ut.getUid().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()
		).collect(Collectors.toList());
	}

	private boolean check(UserTmp user){
		if(StringUtils.isBlank(user.getMobile())){
		    return false;
		}
		if (user.getMobile().contains("_")) {
			return false;
		}
		return true;
	}

	@Override
	protected boolean handleTask(UserTmp user) {
		if(!check(user)){
			UserTmp userUpdate = new UserTmp();
			userUpdate.setGender("synF");
			userUpdate.setUid(user.getUid());
			userTmpMapper.updateByPrimaryKeySelective(userUpdate);
			return true;
		}
		try {
			if (Objects.equals(configs.getOldCustomeOffline(), 1)) {
				ContactCollectionSaveReq contactCollectionSaveReq = new ContactCollectionSaveReq();
				contactCollectionSaveReq.setUid(user.getUid());
				contactCollectionSaveReq.setSourceSystem("user");
				contactCollectionSaveReq.setSourceScene(ContactSourceSceneEnum.SOURCE_SCENE_HB_REGISTER);

				ContactCollectionSaveReq.PhoneInfo phoneInfo = new ContactCollectionSaveReq.PhoneInfo();
				phoneInfo.setPhone(user.getMobile());
				phoneInfo.setPhoneType(PhoneTypeEnum.PHONE_TYPE_REGISTER_PHONE);
				phoneInfo.setUseRelation(ContactRelationEnum.USER_RELATION_SELF);
				phoneInfo.setUseName(user.getNickname());
				phoneInfo.setCreatedAt(user.getUpdatedAt());
				if(StringUtils.isNotBlank(user.getFromAppName())){
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("fromAppName", user.getFromAppName());
					phoneInfo.setExtendInfo(jsonObject.toJSONString());
				}
				contactCollectionSaveReq.setPhoneInfoList(Collections.singletonList(phoneInfo));
				log.info("ContactHistoryJob走的新客户中心：{}", JSONObject.toJSONString(contactCollectionSaveReq));
				customerContactFeignClientProxy.saveContactCollection(contactCollectionSaveReq);
			}else{
				ContactSaveForm contactSaveForm = new ContactSaveForm();
				contactSaveForm.setUid(user.getUid());
				contactSaveForm.setSourceSystem("user");
				contactSaveForm.setSourceScene("SOURCE_SCENE_HB_REGISTER");

				ContactSaveForm.PhoneInfo phoneInfo = new ContactSaveForm.PhoneInfo();
				phoneInfo.setPhone(user.getMobile());
				phoneInfo.setPhoneType("PHONE_TYPE_REGISTER_PHONE");
				phoneInfo.setUserRelation("USER_RELATION_SELF");
				phoneInfo.setUseName(user.getNickname());
				phoneInfo.setCreatedAt(user.getUpdatedAt());
				if(StringUtils.isNotBlank(user.getFromAppName())){
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("fromAppName", user.getFromAppName());
					phoneInfo.setExtendInfo(jsonObject.toJSONString());
				}
				contactSaveForm.setList(Collections.singletonList(phoneInfo));
				log.info("ContactHistoryJob走的老客户中心：{}", JSONObject.toJSONString(contactSaveForm));
				personasFeignClient.contactSave(contactSaveForm);
			}
			userTmpMapper.deleteByPrimaryKey(user.getUid());
		}catch (Exception e){
			log.info("同步用户号码失败：" + e.getMessage());
			if(e.getMessage() != null && e.getMessage().contains("流量超限")){
				return true;
			}
			UserTmp userUpdate = new UserTmp();
			userUpdate.setGender("synF");
			userUpdate.setUid(user.getUid());
			userTmpMapper.updateByPrimaryKeySelective(userUpdate);
			return true;
		}
		return true;
	}
}
