package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserNewLogicConvert;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserNoSuffixMapper;
import cn.caijiajia.user.mapper.UserNoSuffixNewLogicMapper;
import cn.caijiajia.user.mapper.UserSuffixNewLogicMapper;
import cn.caijiajia.user.mapper.UserSuffixOldLogicMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * UserNewLogicCheckJob
 * @author : zds
 * @date : 2024/5/23 9:18
 */
@JobInfo(jobName = "userNewLogicCheckJob")
@Slf4j
public class UserNewLogicCheckJob extends AbstractJobConfigExecutor<User> {

	@Autowired
	private UserNoSuffixMapper userNoSuffixMapper;

	@Autowired
	private UserNewLogicConvert userNewLogicConvert;

	@Autowired
	private UserSuffixOldLogicMapper userSuffixOldLogicMapper;

	@Autowired
	private UserSuffixNewLogicMapper userSuffixNewLogicMapper;

	@Autowired
	private UserNoSuffixNewLogicMapper userNoSuffixNewLogicMapper;

	@Autowired
	private Configs configs;

	/**
	 * 获取任务列表，从数据库中查询符合条件的用户数据。
	 * @param jobConfig 任务配置信息
	 * @return 符合条件的用户列表
	 */
	@Override
	protected List<User> getTasks(JobConfig jobConfig) {
		List<User> users = userNoSuffixMapper.selectByNickNameNotInAndLimit(jobConfig.getStartRangeValue(), jobConfig.getLimitCount());
		for (User user : users) {
			user.setNickname(jobConfig.getStartRangeValue());
		}
		return users;
	}

	/**
	 * 根据分片配置过滤任务列表。
	 * @param allTasks 所有任务列表
	 * @param jobConfig 任务配置信息
	 * @return 分片后的任务列表
	 */
	@Override
	protected List<User> getShardingTasks(List<User> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(o -> {
			String uid = o.getUid();
			return Math.abs(uid.hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem();
		}).collect(Collectors.toList());
	}

	/**
	 * 处理单个任务逻辑，检查用户手机号的状态和格式是否符合预期。
	 * 如果发现异常数据，则记录日志并更新用户状态。
	 * @param o 当前处理的用户对象
	 * @return 是否成功处理任务
	 */
	@Override
	protected boolean handleTask(User o) {
		if (StringUtils.isNotBlank(o.getMobile())
				&& !o.getMobile().contains("_")
				&& !configs.getUserNewLogicNoCheckMobile().contains(o.getMobile())
				&& o.getMobile().length() == 11) {
			List<User> usersByMobileLike = userSuffixOldLogicMapper.findUsersByMobileLike(o.getMobile());
			if (CollectionUtils.isNotEmpty(usersByMobileLike.stream().filter(u -> u.getStatus() == Meta.Status.CLOSED
					&& (u.getMobile().endsWith("_2")
					|| u.getMobile().endsWith("_3")
					|| u.getMobile().endsWith("_4")
					|| u.getMobile().endsWith("_5")
					|| u.getMobile().endsWith("_6")
					|| u.getMobile().endsWith("_7")
					|| u.getMobile().endsWith("_8")
					|| u.getMobile().endsWith("_9")
			)).collect(Collectors.toList()))) {
				// 空跑异常数据：sit环境多次注销注册
				log.info("空跑异常数据：sit环境多次注销注册：{}", usersByMobileLike);
				userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
				return true;
			}

			if (CollectionUtils.isNotEmpty(usersByMobileLike.stream().filter(user ->
					(user.getStatus() == null || user.getStatus() == Meta.Status.NO_PASSWORD)
							&& user.getMobile().contains("_")).collect(Collectors.toList()))) {
				// 空跑异常数据：存在状态正常，但是带下划线的数据
				log.info("空跑异常数据：存在状态正常，但是带下划线的数据：{}", usersByMobileLike);
				userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
				return true;
			}

			if (CollectionUtils.isNotEmpty(usersByMobileLike.stream().filter(user ->
					(user.getStatus() == Meta.Status.CHANGE_MOBILE || user.getStatus() == Meta.Status.API_REPLACE)
							&& !user.getMobile().contains("_")).collect(Collectors.toList()))) {
				// 空跑异常数据：修改手机号状态，但是不带下划线
				log.info("空跑异常数据：修改手机号状态，但是不带下划线：{}", usersByMobileLike);
				userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
				return true;
			}

			List<User> closedAndNormalUser = usersByMobileLike.stream().filter(u ->
					u.getStatus() == Meta.Status.CLOSED
					|| u.getStatus() == null
					|| u.getStatus() == Meta.Status.NO_PASSWORD
			).collect(Collectors.toList());

			if (closedAndNormalUser.size() == 1 && closedAndNormalUser.get(0).getMobile().endsWith("_1")) {
				// 空跑异常数据：修改手机号后，只存在注销_1的一条数据
				log.info("空跑异常数据：修改手机号后，只存在注销_1的一条数据：{}", usersByMobileLike);
				userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
				return true;
			}

			List<User> closedUser = usersByMobileLike.stream().filter(u ->
					u.getStatus() == Meta.Status.CLOSED
			).collect(Collectors.toList());

			List<User> normalUser = usersByMobileLike.stream().filter(u ->
							   u.getStatus() == null
							|| u.getStatus() == Meta.Status.NO_PASSWORD
			).collect(Collectors.toList());

			if (normalUser.isEmpty() && closedUser.size() == 2) {
				closedUser.sort((o1, o2) -> o2.getUpdatedAt().compareTo(o1.getUpdatedAt()));
				User user = closedUser.get(0);
				if (user.getMobile().contains("_")) {
					// 空跑异常数据：两条CLOSED记录，_1的数据更晚
					log.info("空跑异常数据：两条CLOSED记录，_1的数据更晚：{}", usersByMobileLike);
					userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
					return true;
				}
			}
			// 根据手机号和状态为空，查询。
			findByMobileAndStatusIsNull(o.getMobile());
			// 根据手机号查询
			findByMobile(o.getMobile());
			// 根据手机号和状态注销查询
			findByMobileAndStatusClosed(o.getMobile());
			// 根据手机号模糊查询
			findByMobileLike(o.getMobile());
		}
		userNoSuffixMapper.updateVirtualByUid(o.getUid(), o.getNickname());
		return true;
	}

	/**
	 * 根据手机号模糊查询用户数据，并比较新旧逻辑的结果是否一致。
	 * @param mobile 用户手机号
	 */
	private void findByMobileLike(String mobile) {
		List<String> byMobileLike = userSuffixOldLogicMapper.findByMobileLike(mobile);
		List<String> byMobileLike1 = userNewLogicConvert.findByMobileLike(mobile, userSuffixNewLogicMapper.findByMobileLike(mobile)).stream().map(User::getUid).collect(Collectors.toList());
		List<String> byMobileLike2 = userNewLogicConvert.findByMobileLike(mobile, userNoSuffixNewLogicMapper.findByMobileLike(mobile)).stream().map(User::getUid).collect(Collectors.toList());

		byMobileLike.sort(String::compareTo);
		byMobileLike1.sort(String::compareTo);
		byMobileLike2.sort(String::compareTo);

		if (byMobileLike.hashCode() != byMobileLike1.hashCode()
				|| byMobileLike.hashCode() != byMobileLike2.hashCode()) {
			log.info("mobile去除唯一键空跑失败：findByMobileLike : mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileLike, byMobileLike1, byMobileLike2);
		}
	}

	/**
	 * 根据手机号和状态为CLOSED查询用户数据，并比较新旧逻辑的结果是否一致。
	 * @param mobile 用户手机号
	 */
	private void findByMobileAndStatusClosed(String mobile) {
		List<String> byMobileAndStatusClosed = userSuffixOldLogicMapper.findByMobileAndStatusClosed(mobile);
		List<String> byMobileAndStatusClosed1 = userNewLogicConvert.findByMobileAndStatusClosed(mobile, userSuffixNewLogicMapper.findByMobileAndStatusClosed(mobile)).stream().map(User::getUid).collect(Collectors.toList());
		List<String> byMobileAndStatusClosed2 = userNewLogicConvert.findByMobileAndStatusClosed(mobile, userNoSuffixNewLogicMapper.findByMobileAndStatusClosed(mobile)).stream().map(User::getUid).collect(Collectors.toList());

		byMobileAndStatusClosed.sort(String::compareTo);
		byMobileAndStatusClosed1.sort(String::compareTo);
		byMobileAndStatusClosed2.sort(String::compareTo);
		if (byMobileAndStatusClosed.hashCode() != byMobileAndStatusClosed1.hashCode()
				|| byMobileAndStatusClosed.hashCode() != byMobileAndStatusClosed2.hashCode()) {
			log.info("mobile去除唯一键空跑失败：findByMobileAndStatusClosed : mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileAndStatusClosed, byMobileAndStatusClosed1, byMobileAndStatusClosed2);
		}
	}

	/**
	 * 根据手机号查询用户数据，并比较新旧逻辑的结果是否一致。
	 * @param mobile 用户手机号
	 */
	private void findByMobile(String mobile) {
		String byMobileAndStatusIsNull = userSuffixOldLogicMapper.findByMobile(mobile);
		User byMobileAndStatusIsNull2 = userNewLogicConvert.findByMobile(mobile, userSuffixNewLogicMapper.findByMobile(mobile));
		User byMobileAndStatusIsNull1 = userNewLogicConvert.findByMobile(mobile, userNoSuffixNewLogicMapper.findByMobile(mobile));

		if (!isAllNullOrAllNotNull(byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1)) {
			log.info("mobile去除唯一键空跑失败：findByMobile 部分结果为空部分不为空 ，mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1);
			return;
		}
		if (byMobileAndStatusIsNull != null) {
			if (!Objects.equals(byMobileAndStatusIsNull, byMobileAndStatusIsNull2.getUid()) || !Objects.equals(byMobileAndStatusIsNull, byMobileAndStatusIsNull1.getUid())) {
				log.info("mobile去除唯一键空跑失败：findByMobile uid不一致 ，mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1);
			}
		}
	}

	/**
	 * 根据手机号和状态为空查询用户数据，并比较新旧逻辑的结果是否一致。
	 * @param mobile 用户手机号
	 */
	private void findByMobileAndStatusIsNull(String mobile) {
		String byMobileAndStatusIsNull = userSuffixOldLogicMapper.findByMobileAndStatusIsNull(mobile);
		User byMobileAndStatusIsNull2 = userNewLogicConvert.findByMobileAndStatusIsNull(mobile, userSuffixNewLogicMapper.findByMobileAndStatusIsNull(mobile));
		User byMobileAndStatusIsNull1 = userNewLogicConvert.findByMobileAndStatusIsNull(mobile, userNoSuffixNewLogicMapper.findByMobileAndStatusIsNull(mobile));

		if (!isAllNullOrAllNotNull(byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1)) {
			log.info("mobile去除唯一键空跑失败：findByMobileAndStatusIsNull 部分结果为空部分不为空 ，mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1);
			return;
		}
		if (byMobileAndStatusIsNull != null) {
			if (!Objects.equals(byMobileAndStatusIsNull, byMobileAndStatusIsNull2.getUid()) || !Objects.equals(byMobileAndStatusIsNull, byMobileAndStatusIsNull1.getUid())) {
				log.info("mobile去除唯一键空跑失败：findByMobileAndStatusIsNull uid不一致 ，mobile:{},o1:{},o2:{},o3:{}", mobile, byMobileAndStatusIsNull, byMobileAndStatusIsNull2, byMobileAndStatusIsNull1);
			}
		}
	}

	/**
	 * 判断三个对象是否全部为null或全部不为null。
	 * @param o1 对象1
	 * @param o2 对象2
	 * @param o3 对象3
	 * @return 是否满足条件
	 */
	private boolean isAllNullOrAllNotNull(Object o1, Object o2, Object o3) {
		List<Boolean> collect = Stream.of(o1, o2, o3).map(Objects::isNull).distinct().collect(Collectors.toList());
		return collect.size() == 1;
	}

}
