package cn.caijiajia.user.job;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserTemp1;
import cn.caijiajia.user.feignDelegate.EgressGatewayFeignClient;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserTemp1Mapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2023/4/9 下午 4:17
 */
@Service
@JobInfo
@Slf4j
public class AvatarUserFetcherJob extends AbstractJobConfigExecutor<UserTemp1> {
	@Autowired
	private UserDao userDao;

	@Autowired
	private UserTemp1Mapper userTemp1Mapper;

	@Autowired
	private EgressGatewayFeignClient egressGatewayFeignClient;

	@Autowired
	private OssService ossService;

	@Autowired
	private Configs configs;

	@Override
	protected List<UserTemp1> getTasks(JobConfig jobConfig) {
		if (StringUtils.isBlank(jobConfig.getStartRangeValue())) {
			// a_succ、a_fail。
			return userTemp1Mapper.selectByStatusNotIn(Arrays.asList("a_succ", "a_fail"), jobConfig.getLimitCount());
		} else {
			return userTemp1Mapper.selectByStatus(jobConfig.getStartRangeValue(), jobConfig.getLimitCount());
		}
	}

	@Override
	protected List<UserTemp1> getShardingTasks(List<UserTemp1> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(ut -> Math.abs(ut.getUid().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()
		).collect(Collectors.toList());
	}

	@Override
	protected boolean handleTask(UserTemp1 user) {
		if (StringUtils.isNotBlank(user.getAvatar())) {
			if (user.getAvatar().contains("lattehtml.lattebank.com")) {
				try {
					String replace = user.getAvatar().replace("http://lattehtml.lattebank.com/", "").replace("https://lattehtml.lattebank.com/", "");
					byte[] bytes = egressGatewayFeignClient.get(replace);
					//更新用户头像
					String[] split = replace.split("\\.");
					writeToOss(bytes, user.getUid() + "." + split[1]);

					User userForUpdate = new User();
					userForUpdate.setUid(user.getUid());
					userForUpdate.setAvatar(configs.getAvatarUserConfig().getUrl() + user.getUid() + "." + split[1]);
					userDao.updateUserProfile(userForUpdate);
					userTemp1Mapper.updateStatusByUid("a_succ", user.getUid());
				} catch (Exception e) {
					log.info("迁移头像失败！", e);
					userTemp1Mapper.updateStatusByUid("a_fail", user.getUid());
				}
			} else {
				userTemp1Mapper.updateStatusByUid("a_succ", user.getUid());
			}
		} else {
			userTemp1Mapper.updateStatusByUid("a_succ", user.getUid());
		}
		return true;
	}

	public void writeToOss(byte[] bytes, String fileName) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);//转化为输入流
		ossService.uploadFile(configs.getAvatarUserConfig().getBucketName(), "user/avatar/" + fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
	}

	public boolean testTask(UserTemp1 user){
		return handleTask(user);
	}

}
