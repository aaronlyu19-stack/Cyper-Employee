package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.common.resp.UserResp;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.PersonasUserTemp;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.feignDelegate.PersonasFeignDelegator;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.PersonasUserTempMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 迁移假注册到user系统
 * @author : zds
 * @date : 2024/5/23 9:18
 */
@JobInfo(jobName = "transferUserJob")
@Slf4j
public class TransferUserJob extends AbstractJobConfigExecutor<PersonasUserTemp> {

	@Autowired
	private PersonasUserTempMapper personasUserTempMapper;
	@Autowired
	private PersonasFeignDelegator personasFeignDelegator;
	@Autowired
	private UserRegistryDao userRegistryDao;


	private static final String success = "syn_success";
	private static final String fail = "syn_fail";

	@Override
	protected List<PersonasUserTemp> getTasks(JobConfig jobConfig) {
		return personasUserTempMapper.selectAllByCustomerNoNotIn(Arrays.asList(success, fail), jobConfig.getLimitCount());
	}

	@Override
	protected List<PersonasUserTemp> getShardingTasks(List<PersonasUserTemp> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(o -> {
			String uid = o.getUid();
			return Math.abs(uid.hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem();
		}).collect(Collectors.toList());
	}

	@Override
	protected boolean handleTask(PersonasUserTemp o) {
		try {
			UserResp personasUser = personasFeignDelegator.getUserById(o.getId());
			// 可能已经被删除了。
			if (personasUser != null) {
				UserRegistry oneByUid = userRegistryDao.getOneByUid(personasUser.getUid());
				if (oneByUid == null) {
					UserRegistry userRegistry = new UserRegistry();
					userRegistry.setMobile(personasUser.getMobile());
					userRegistry.setUid(personasUser.getUid());
					userRegistry.setMobileMd5(DigestUtils.md5Hex(personasUser.getMobile()));
					userRegistry.setStatus(personasUser.getStatus());
					userRegistry.setCreatedAt(personasUser.getCreatedAt());
					userRegistry.setUpdatedAt(personasUser.getUpdatedAt());
					userRegistryDao.saveUserRegistry(userRegistry);
				} else {
					oneByUid.setMobile(personasUser.getMobile());
					oneByUid.setUid(personasUser.getUid());
					oneByUid.setMobileMd5(DigestUtils.md5Hex(personasUser.getMobile()));
					oneByUid.setStatus(personasUser.getStatus());
					oneByUid.setCreatedAt(personasUser.getCreatedAt());
					oneByUid.setUpdatedAt(personasUser.getUpdatedAt());
					userRegistryDao.updateByPrimaryKey(oneByUid);
				}
			}

			updatePersonasUserStats(success, o.getId());
		} catch (Exception e) {
			log.info("同步假注册失败", e);
			updatePersonasUserStats(fail, o.getId());
		}
		return true;
	}

	private void updatePersonasUserStats(String stats, Long id) {
		PersonasUserTemp personasUserTemp = new PersonasUserTemp();
		personasUserTemp.setId(id);
		personasUserTemp.setCustomerNo(stats);
		personasUserTempMapper.updateByPrimaryKeySelective(personasUserTemp);
	}

}
