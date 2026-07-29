package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.domain.UserWeixinNewTemp;
import cn.caijiajia.user.domain.UserWeixinNewTempExample;
import cn.caijiajia.user.feignDelegate.WxgatewayFeignClientV2;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserWeixinNewTempMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : zds
 * @date : 2023/12/4 14:30
 */
@Service
@JobInfo
@Slf4j
public class FetcherWeixinUnionIdJob extends AbstractJobConfigExecutor<UserWeixinNewTemp> {

	@Autowired
	private UserWeixinNewTempMapper userWeixinNewTempMapper;

	@Autowired
	private WxgatewayFeignClientV2 wxgatewayFeignClientV2;

	@Autowired
	private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

	@Override
	protected List<UserWeixinNewTemp> getTasks(JobConfig jobConfig) {
		// 当成id处理
		if (StringUtils.isNotBlank(jobConfig.getStartRangeValue())) {
			List<Long> ids = Arrays.stream(jobConfig.getStartRangeValue().split(",")).map(Long::parseLong).collect(Collectors.toList());
			UserWeixinNewTempExample example = new UserWeixinNewTempExample();
			example.createCriteria().andIdIn(ids);
			return userWeixinNewTempMapper.selectByExample(example);
		} else {
			UserWeixinNewTempExample example = new UserWeixinNewTempExample();
			example.createCriteria().andStatusNotIn(Arrays.asList("a_succ", "a_fail", "a_no_need", "a_no_foll"));
			example.or().andStatusIsNull();
			if(StringUtils.isBlank(jobConfig.getEndRangeValue())){
				example.setOrderByClause(" status limit " + jobConfig.getLimitCount());
			}else{
				example.setOrderByClause(" id desc limit " + jobConfig.getLimitCount());
			}
			return userWeixinNewTempMapper.selectByExample(example);
		}
	}

	@Override
	protected List<UserWeixinNewTemp> getShardingTasks(List<UserWeixinNewTemp> allTasks, JobConfig jobConfig) {
		// 分片处理
		if (jobConfig.getShardingTotal() <= 1) {
			return allTasks;
		}
		return allTasks.stream()
				.filter(r -> r.hashCode() % jobConfig.getShardingTotal() == jobConfig.getShardingItem())
				.collect(Collectors.toList());
	}

	@Override
	protected boolean handleTask(UserWeixinNewTemp user) {
		Map<String, Object> userInfo;
		try {
			userInfo = wxgatewayFeignClientV2.showUser(user.getBindFrom(), user.getOpenId());
		} catch (Exception e) {
			log.info("获取微信用户信息失败", e);
			updateStatusById(user.getId(), "a_fail");
			return true;
		}
		if (userInfo == null || userInfo.get("unionid") == null || StringUtils.isBlank(userInfo.get("unionid").toString())) {
			updateStatusById(user.getId(), "a_no_foll");
			return true;
		}
		String unionid = userInfo.get("unionid").toString();

		if (Objects.equals(user.getUnionId(), unionid)) {
			updateStatusById(user.getId(), "a_no_need");
			return true;
		}

		updateUnionIdById(user.getId(), unionid);
		updateStatusById(user.getId(), "a_succ");
		return true;
	}

	private void updateUnionIdById(Long id, String unionId) {
		thirdPartyUserGzhProxy.updateUnionIdById(unionId, id);
	}

	private void updateStatusById(Long id, String status) {
		UserWeixinNewTemp userWeixinNewTemp = new UserWeixinNewTemp();
		userWeixinNewTemp.setId(id);
		userWeixinNewTemp.setStatus(status);
		userWeixinNewTempMapper.updateByPrimaryKeySelective(userWeixinNewTemp);
	}

}
