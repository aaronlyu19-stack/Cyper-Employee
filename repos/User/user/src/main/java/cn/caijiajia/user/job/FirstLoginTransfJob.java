package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.UserFirstLoginRecord;
import cn.caijiajia.user.domain.UserFirstTemp;
import cn.caijiajia.user.domain.UserLoginRecordFirstTemp;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserFirstTempMapper;
import cn.caijiajia.user.mapper.UserLoginRecordFirstTempMapper;
import cn.caijiajia.user.service.FirstLoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2022/7/18 上午 11:59
 */
@JobInfo(jobName = "firstLoginTransfJob")
@Slf4j
public class FirstLoginTransfJob extends AbstractJobConfigExecutor<Object> {

	@Autowired
	private UserFirstTempMapper userFirstTempMapper;

	@Autowired
	private UserLoginRecordFirstTempMapper userLoginRecordFirstTempMapper;

	@Autowired
	private FirstLoginService firstLoginService;

	@Autowired
	private Configs configs;

	@Override
	protected List<Object> getTasks(JobConfig jobConfig) {
		List<UserFirstTemp> userFirstTemp = userFirstTempMapper.selectByStatusNot("_FAIL", jobConfig.getLimitCount());
		List<UserLoginRecordFirstTemp> fail = userLoginRecordFirstTempMapper.selectByImeiNot("_FAIL", jobConfig.getLimitCount());
		List<Object> result = new ArrayList<>();
		result.addAll(userFirstTemp);
		result.addAll(fail);
		return result;
	}

	@Override
	protected List<Object> getShardingTasks(List<Object> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(o -> {
			String uid;
			if (o instanceof UserFirstTemp) {
				uid = ((UserFirstTemp) o).getUid();
			} else {
				uid = ((UserLoginRecordFirstTemp) o).getUid();
			}
			return Math.abs(uid.hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem();
		}).collect(Collectors.toList());
	}


	@Override
	protected boolean handleTask(Object user) {
		UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
		if (user instanceof UserFirstTemp) {
			UserFirstTemp userFirstTemp = (UserFirstTemp) user;

			userFirstLoginRecord.setUid(userFirstTemp.getUid());
			userFirstLoginRecord.setFirstCjjId(userFirstTemp.getFirstCjjId());
			userFirstLoginRecord.setAppName(userFirstTemp.getFromAppName());
			userFirstLoginRecord.setProvince(userFirstTemp.getProvince());
			userFirstLoginRecord.setCity(userFirstTemp.getCity());
			userFirstLoginRecord.setFirstLoginAt(userFirstTemp.getCreatedAt());
			userFirstLoginRecord.setCreatedAt(userFirstTemp.getCreatedAt());
			userFirstLoginRecord.setUpdatedAt(userFirstTemp.getUpdatedAt());

			if(configs.getNotApi().containsKey(((UserFirstTemp) user).getFromAppName())){
				userFirstLoginRecord.setIsolationType("ignore");
			}
		} else {
			UserLoginRecordFirstTemp userLoginRecordFirstTemp = (UserLoginRecordFirstTemp) user;

			userFirstLoginRecord.setUid(userLoginRecordFirstTemp.getUid());
			userFirstLoginRecord.setFirstCjjId(userLoginRecordFirstTemp.getCjjId());
			userFirstLoginRecord.setAppName(userLoginRecordFirstTemp.getAppName());
			userFirstLoginRecord.setOsName(userLoginRecordFirstTemp.getOsName());
			userFirstLoginRecord.setFirstLoginAt(userLoginRecordFirstTemp.getCreatedAt());
			userFirstLoginRecord.setCreatedAt(userLoginRecordFirstTemp.getCreatedAt());
			userFirstLoginRecord.setUpdatedAt(userLoginRecordFirstTemp.getUpdatedAt());
		}
		try {
			firstLoginService.saveFirstLoginRecord(userFirstLoginRecord);
		} catch (Exception e) {
			if (user instanceof UserFirstTemp) {
				UserFirstTemp userFirstTemp = new UserFirstTemp();
				userFirstTemp.setStatus("_FAIL");
				userFirstTemp.setUid(((UserFirstTemp) user).getUid());
				userFirstTempMapper.updateByPrimaryKeySelective(userFirstTemp);
			} else {
				UserLoginRecordFirstTemp userLoginRecordFirstTemp = new UserLoginRecordFirstTemp();
				userLoginRecordFirstTemp.setImei("_FAIL");
				userLoginRecordFirstTemp.setId(((UserLoginRecordFirstTemp) user).getId());
				userLoginRecordFirstTempMapper.updateByPrimaryKeySelective(userLoginRecordFirstTemp);
			}
		}
		if (user instanceof UserFirstTemp) {
			userFirstTempMapper.deleteByPrimaryKey(((UserFirstTemp) user).getUid());
		} else {
			userLoginRecordFirstTempMapper.deleteByPrimaryKey(((UserLoginRecordFirstTemp) user).getId());
		}
		return true;
	}
}
