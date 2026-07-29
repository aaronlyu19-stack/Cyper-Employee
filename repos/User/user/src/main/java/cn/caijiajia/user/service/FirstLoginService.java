package cn.caijiajia.user.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.domain.UserFirstLoginRecord;
import cn.caijiajia.user.mapper.UserFirstLoginRecordMapper;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2022/7/15 下午 5:04
 */
@Service
@Slf4j
public class FirstLoginService {

	@Autowired
	private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

	@Resource
	private DistributedLock distributedLock;


	/**
	 * 首登表历史数据整理，uid第一次进来的时候，要将历史数据整理一下。
	 *
	 * @param uid
	 */
	private void neaten(String uid) {
		List<UserFirstLoginRecord> userFirstLoginRecords = userFirstLoginRecordMapper.selectByUid(uid);
		userFirstLoginRecords.forEach(userFirstLoginRecord -> {
			if (StringUtils.isBlank(userFirstLoginRecord.getAppName())) {
				userFirstLoginRecord.setAppName("hb");
			}
		});
		UserFirstLoginRecord globalFirstLogin = userFirstLoginRecords.stream().min(Comparator.comparing(UserFirstLoginRecord::getFirstLoginAt)).orElse(null);

		UserFirstLoginRecord globalFirstLoginNew = new UserFirstLoginRecord();
		BeanUtil.copyProperties(globalFirstLogin, globalFirstLoginNew);
		globalFirstLoginNew.setId(null);
		globalFirstLoginNew.setIsolationType("GLOBAL_FIRST_LOGIN");


		Map<String, List<UserFirstLoginRecord>> byFromApp = userFirstLoginRecords.stream().collect(Collectors.groupingBy(UserFirstLoginRecord::getAppName));
		List<UserFirstLoginRecord> byFromAppList = new ArrayList<>();
		byFromApp.forEach((s, userFirstLoginRecords1) -> {
			UserFirstLoginRecord userFirstLoginRecordByApp = userFirstLoginRecords1.stream().min(Comparator.comparing(UserFirstLoginRecord::getFirstLoginAt)).orElse(null);
			if (userFirstLoginRecordByApp != null) {
				UserFirstLoginRecord userFirstLoginRecordByAppNew = new UserFirstLoginRecord();
				BeanUtil.copyProperties(userFirstLoginRecordByApp, userFirstLoginRecordByAppNew);
				userFirstLoginRecordByAppNew.setId(null);
				userFirstLoginRecordByAppNew.setIsolationType("BY_APP_FIRST_LOGIN");
				byFromAppList.add(userFirstLoginRecordByAppNew);
			}
		});
		userFirstLoginRecordMapper.deleteByIdIn(userFirstLoginRecords.stream().map(UserFirstLoginRecord::getId).collect(Collectors.toList()));
		byFromAppList.add(globalFirstLoginNew);
		userFirstLoginRecordMapper.batchInsert(byFromAppList);
	}


	public void saveFirstLoginRecord(UserFirstLoginRecord userFirstLoginRecord) {
		if (userFirstLoginRecord == null || StringUtils.isBlank(userFirstLoginRecord.getUid())) {
			log.error("记录首登失败，入参不能为空，或者uid不能为空，或者appName不能为空");
			return;
		}
		if(StringUtils.isBlank(userFirstLoginRecord.getAppName())){
			userFirstLoginRecord.setAppName("hb");
		}

		String key = String.format("saveFirstLoginRecord_%s", userFirstLoginRecord.getUid());
		try {
			distributedLock.lock(key);
			UserFirstLoginRecord dbRecord = userFirstLoginRecordMapper.selectByUidOrderByFirstLoginAtDesc(userFirstLoginRecord.getUid());
			if (dbRecord != null && StringUtils.isBlank(dbRecord.getIsolationType())) {
				//第一次，需要整理历史数据。
				neaten(userFirstLoginRecord.getUid());
			}
			//导历史数据的特殊处理
			if("ignore".equals(userFirstLoginRecord.getIsolationType())){
			    return;
			}
			//全渠道首登。
			UserFirstLoginRecord globalFirstLogin = userFirstLoginRecordMapper.selectByUidAndIsolationType(userFirstLoginRecord.getUid(), "GLOBAL_FIRST_LOGIN");
			if (globalFirstLogin == null) {
				UserFirstLoginRecord userFirstLoginRecordNew = new UserFirstLoginRecord();
				BeanUtil.copyProperties(userFirstLoginRecord, userFirstLoginRecordNew);
				userFirstLoginRecordNew.setIsolationType("GLOBAL_FIRST_LOGIN");
				userFirstLoginRecordMapper.insertSelective(userFirstLoginRecordNew);
			} else {
				//导历史数据的时候，可能不为空
				if (userFirstLoginRecord.getFirstLoginAt() != null && userFirstLoginRecord.getFirstLoginAt().before(globalFirstLogin.getFirstLoginAt())) {
					userFirstLoginRecordMapper.deleteByPrimaryKey(globalFirstLogin.getId());
					UserFirstLoginRecord userFirstLoginRecordNew = new UserFirstLoginRecord();
					BeanUtil.copyProperties(userFirstLoginRecord, userFirstLoginRecordNew);
					userFirstLoginRecordNew.setIsolationType("GLOBAL_FIRST_LOGIN");
					userFirstLoginRecordMapper.insertSelective(userFirstLoginRecordNew);
				}
			}

			//by渠道首登。
			UserFirstLoginRecord byAppFirstLogin = userFirstLoginRecordMapper.selectByUidAndAppNameAndIsolationType(userFirstLoginRecord.getUid(), userFirstLoginRecord.getAppName(), "BY_APP_FIRST_LOGIN");
			if (byAppFirstLogin == null) {
				UserFirstLoginRecord userFirstLoginRecordNew = new UserFirstLoginRecord();
				BeanUtil.copyProperties(userFirstLoginRecord, userFirstLoginRecordNew);
				userFirstLoginRecordNew.setIsolationType("BY_APP_FIRST_LOGIN");
				userFirstLoginRecordMapper.insertSelective(userFirstLoginRecordNew);
			} else {
				//导历史数据的时候，可能不为空
				if (userFirstLoginRecord.getFirstLoginAt() != null && userFirstLoginRecord.getFirstLoginAt().before(byAppFirstLogin.getFirstLoginAt())) {
					userFirstLoginRecordMapper.deleteByPrimaryKey(byAppFirstLogin.getId());
					UserFirstLoginRecord userFirstLoginRecordNew = new UserFirstLoginRecord();
					BeanUtil.copyProperties(userFirstLoginRecord, userFirstLoginRecordNew);
					userFirstLoginRecordNew.setIsolationType("BY_APP_FIRST_LOGIN");
					userFirstLoginRecordMapper.insertSelective(userFirstLoginRecordNew);
				}
			}

		} finally {
			distributedLock.unlock(key);
		}

	}

}
