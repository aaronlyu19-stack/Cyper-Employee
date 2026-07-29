package cn.caijiajia.user.channeluser.migration.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import cn.caijiajia.user.channeluser.migration.dto.UserDeleteAndChangeMobileCsvDto;
import cn.caijiajia.user.channeluser.migration.service.OssStreamReaderResumeService;
import cn.caijiajia.user.configuration.SwitchConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.AsyncTaskExecutor;

/**
 * 错误用户删除和手机号修正Job
 * <p>
 * 从OSS读取需要处理的用户UID映射关系,处理一个用户对应多个错误UID的情况
 * <p>
 * 执行逻辑:
 * <ol>
 *   <li>读取CSV文件,解析正常uid和异常uid1、uid2</li>
 *   <li>查询SHHB渠道三个UID对应的用户数据</li>
 *   <li>从异常用户中获取创建时间最新的手机号,更新到正常用户</li>
 *   <li>删除异常用户数据</li>
 * </ol>
 *
 * @author : claude
 */
@JobInfo
@Slf4j
public class DeleteErrorUserAndUpdateMobileJob extends OssMigrationJob {

	/**
	 * 数禾渠道常量
	 */
	private static final String CHANNEL_SHHB = "SHHB";

	/**
	 * 开关开启值
	 */
	private static final int SWITCH_ON = 1;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private ChannelUserDao channelUserDao;

	@Autowired
	private AsyncTaskExecutor migrationThreadPoolExecutor;

	/**
	 * 获取行处理器
	 * <p>
	 * 处理CSV文件中的每一行数据,执行错误用户删除和手机号修正逻辑
	 * <p>
	 * 处理流程:
	 * <ol>
	 *   <li>解析CSV行数据,获取正常uid和异常uid1、uid2</li>
	 *   <li>查询三个UID在SHHB渠道的用户数据</li>
	 *   <li>校验数据完整性(正常用户必须存在,至少有一个异常用户)</li>
	 *   <li>从异常用户中获取创建时间最新的手机号</li>
	 *   <li>将该手机号更新到正常用户,保持updatedAt不变</li>
	 *   <li>删除异常用户数据</li>
	 * </ol>
	 *
	 * @param jobConfig Job配置
	 * @return 行处理器实例
	 */
	@Override
	protected OssStreamReaderResumeService.LineProcessor getLineProcessor(MigrationJobConfig jobConfig) {
		return line -> {
			migrationThreadPoolExecutor.submit(() -> {
				try {
					// 1. 解析CSV行数据
					UserDeleteAndChangeMobileCsvDto csvDto = UserDeleteAndChangeMobileCsvDto.parseLine(line);
					if (csvDto == null) {
						log.warn("[错误用户删除Job] 解析CSV行失败, line={}", line);
						return;
					}

					String uid = csvDto.getUid();
					String uid1 = csvDto.getUid1();
					String uid2 = csvDto.getUid2();

					if (StringUtils.isBlank(uid)) {
						log.warn("[错误用户删除Job] 正常uid为空, line={}", line);
						return;
					}

					// 2. 查询SHHB渠道的三个UID对应的用户数据
					ChannelUser firstUser = channelUserDao.getOneByChannelAndUid(CHANNEL_SHHB, uid);
					ChannelUser secondUser = StringUtils.isNotBlank(uid1) ?
							channelUserDao.getOneByChannelAndUid(CHANNEL_SHHB, uid1) : null;
					ChannelUser thirdUser = StringUtils.isNotBlank(uid2) ?
							channelUserDao.getOneByChannelAndUid(CHANNEL_SHHB, uid2) : null;

					// 3. 校验数据完整性
					if (firstUser == null) {
						log.warn("[错误用户删除Job] 正常用户不存在, uid={}", uid);
						return;
					}

					// 4. 获取要更新的手机号
					String newMobile;
					if (secondUser == null && thirdUser == null) {
						// 异常用户都不存在时,使用CSV中的mobile字段
						if (StringUtils.isBlank(csvDto.getMobile())) {
							log.error("[错误用户删除Job] 异常用户都不存在且CSV中mobile为空, uid={}, uid1={}, uid2={}", uid, uid1, uid2);
							return;
						}
						newMobile = csvDto.getMobile();
						log.info("[错误用户删除Job] 异常用户都不存在,使用CSV中的mobile, normalUid={}, mobile={}", uid, newMobile);
					} else {
						// 从异常用户中获取创建时间最新的那条记录的手机号
						ChannelUser latestErrorUser = getLatestUser(secondUser, thirdUser);
						if (latestErrorUser == null || StringUtils.isBlank(latestErrorUser.getMobile())) {
							log.warn("[错误用户删除Job] 无法获取有效的异常用户手机号, uid={}, uid1={}, uid2={}", uid, uid1, uid2);
							return;
						}
						newMobile = latestErrorUser.getMobile();
						log.info("[错误用户删除Job] 获取到最新异常用户手机号, normalUid={}, errorUid={}, mobile={}",
								uid, latestErrorUser.getUid(), newMobile);
					}

					// 5. 将手机号更新到正常用户,保持updatedAt不变
					channelUserDao.updateMobileWithoutUpdatingTime(CHANNEL_SHHB, uid, newMobile, firstUser.getUpdatedAt());
					log.info("[错误用户删除Job] 更新正常用户手机号成功, uid={}, newMobile={}", uid, newMobile);

					// 6. 删除异常用户数据
					if (secondUser != null) {
						int deleteCount = channelUserDao.deleteByChannelAndUid(CHANNEL_SHHB, uid1);
						if (deleteCount > 0) {
							log.info("[错误用户删除Job] 删除异常用户成功, uid={}", uid1);
						} else {
							log.error("[错误用户删除Job] 删除异常用户失败, uid={}", uid1);
						}
					}
					if (thirdUser != null) {
						int deleteCount = channelUserDao.deleteByChannelAndUid(CHANNEL_SHHB, uid2);
						if (deleteCount > 0) {
							log.info("[错误用户删除Job] 删除异常用户成功, uid={}", uid2);
						} else {
							log.error("[错误用户删除Job] 删除异常用户失败, uid={}", uid2);
						}
					}

				} catch (Exception e) {
					log.error("[错误用户删除Job] 处理失败, line={}", line, e);
				}
			});
		};
	}

	/**
	 * 从两个用户中获取创建时间最新的那个
	 * <p>
	 * 如果只有一个用户非空,则返回该用户
	 * 如果两个用户都非空,返回createdAt时间较晚的那个
	 *
	 * @param user1 用户1
	 * @param user2 用户2
	 * @return 创建时间最新的用户, 如果都为空则返回null
	 */
	private ChannelUser getLatestUser(ChannelUser user1, ChannelUser user2) {
		if (user1 == null) {
			return user2;
		}
		if (user2 == null) {
			return user1;
		}
		// 比较创建时间,返回时间较晚的
		if (user1.getCreatedAt() == null) {
			return user2;
		}
		if (user2.getCreatedAt() == null) {
			return user1;
		}
		return user1.getCreatedAt().after(user2.getCreatedAt()) ? user1 : user2;
	}

	/**
	 * 获取开关检查处理器
	 * <p>
	 * 通过配置开关控制Job是否执行
	 *
	 * @param jobConfig Job配置
	 * @return 开关检查处理器实例, 当开关值为1时返回true表示允许执行
	 */
	@Override
	protected OssStreamReaderResumeService.SwitchProcessor getSwitchProcessor(MigrationJobConfig jobConfig) {
		return () -> switchConfig.getDeleteErrorUserAndUpdateMobileSwitch() == SWITCH_ON;
	}
}
