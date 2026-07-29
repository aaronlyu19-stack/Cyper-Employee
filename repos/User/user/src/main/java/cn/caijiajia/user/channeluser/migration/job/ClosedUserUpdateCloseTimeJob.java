package cn.caijiajia.user.channeluser.migration.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import cn.caijiajia.user.channeluser.migration.dto.UserClosedAtCsvDto;
import cn.caijiajia.user.channeluser.migration.service.OssStreamReaderResumeService;
import cn.caijiajia.user.configuration.SwitchConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.AsyncTaskExecutor;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 注销用户关闭时间修正Job
 * <p>
 * 从OSS读取注销用户的uid和closeAt映射关系,将历史注销用户的closeAt时间修正到channel_user表
 * <p>
 * 执行逻辑:
 * <ol>
 *   <li>读取CSV文件,解析uid和closeAt</li>
 *   <li>查询SHHB渠道的用户数据,验证用户是否已注销</li>
 *   <li>更新SHHB渠道用户的closeAt时间,保持updatedAt不变</li>
 *   <li>同步更新该uid下其他渠道已注销用户的closeAt时间</li>
 * </ol>
 *
 * @author : claude
 */
@JobInfo
@Slf4j
public class ClosedUserUpdateCloseTimeJob extends OssMigrationJob {

	/**
	 * 数禾渠道常量
	 */
	private static final String CHANNEL_SHHB = "SHHB";

	/**
	 * CSV文件中时间格式(使用ThreadLocal保证线程安全)
	 */
	private static final ThreadLocal<SimpleDateFormat> DATE_FORMAT =
			ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

	/**
	 * 开关开启值
	 */
	private static final int SWITCH_ON = 1;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private AsyncTaskExecutor migrationThreadPoolExecutor;

	@Autowired
	private ChannelUserDao channelUserDao;


	/**
	 * 获取行处理器
	 * <p>
	 * 处理CSV文件中的每一行数据,执行注销时间修正逻辑
	 * <p>
	 * 处理流程:
	 * <ol>
	 *   <li>解析CSV行数据,提取uid和closeAt</li>
	 *   <li>验证SHHB渠道用户存在且已注销</li>
	 *   <li>更新SHHB渠道用户的closeAt,保持updatedAt不变</li>
	 *   <li>同步更新该uid下其他渠道已注销用户的closeAt</li>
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
					UserClosedAtCsvDto userClosedAtCsvDto = UserClosedAtCsvDto.parseLine(line);
					if (userClosedAtCsvDto == null) {
						log.warn("[注销时间修正Job] 解析CSV行失败, line={}", line);
						return;
					}

					String uid = userClosedAtCsvDto.getUid();
					String closedAtStr = userClosedAtCsvDto.getClosedAt();

					if (StringUtils.isBlank(uid) || StringUtils.isBlank(closedAtStr)) {
						log.warn("[注销时间修正Job] uid或closedAt为空, uid={}, closedAt={}", uid, closedAtStr);
						return;
					}

					// 2. 解析关闭时间字符串为Date对象
					Date closeAt;
					try {
						closeAt = DATE_FORMAT.get().parse(closedAtStr);
					} catch (ParseException e) {
						log.error("[注销时间修正Job] 解析关闭时间失败, uid={}, closedAt={}", uid, closedAtStr, e);
						return;
					}

					// 3. 查询SHHB渠道用户数据
					ChannelUser shhbUser = channelUserDao.getOneByChannelAndUid(CHANNEL_SHHB, uid);
					if (shhbUser == null) {
						log.warn("[注销时间修正Job] SHHB渠道用户不存在, uid={}", uid);
						return;
					}

					// 4. 校验用户必须是已注销状态
					if (!ChannelUserDao.UserStatus.CLOSED.equals(shhbUser.getStatus())) {
						log.warn("[注销时间修正Job] SHHB渠道用户未注销, uid={}, status={}", uid, shhbUser.getStatus());
						return;
					}

					// 5. 更新SHHB渠道用户的closeAt时间,传入原updatedAt保持不变
					channelUserDao.updateCloseAtByChannelAndUid(CHANNEL_SHHB, uid, closeAt, shhbUser.getUpdatedAt());
					log.info("[注销时间修正Job] 更新SHHB渠道用户closeAt成功, uid={}, closeAt={}", uid, closedAtStr);

					// 6. 同步更新该uid下其他渠道已注销用户的closeAt
					List<ChannelUser> allChannelUsers = channelUserDao.getByUid(uid);
					for (ChannelUser user : allChannelUsers) {
						// 跳过SHHB渠道(已经更新过)
						if (CHANNEL_SHHB.equals(user.getChannel())) {
							continue;
						}
						// 只更新已注销状态的用户
						if (ChannelUserDao.UserStatus.CLOSED.equals(user.getStatus())) {
							channelUserDao.updateCloseAtByChannelAndUid(user.getChannel(), uid, closeAt, user.getUpdatedAt());
							log.info("[注销时间修正Job] 更新其他渠道用户closeAt成功, channel={}, uid={}, closeAt={}",
									user.getChannel(), uid, closedAtStr);
						}
					}
				} catch (Exception e) {
					log.error("[注销时间修正Job] 处理失败, line={}", line, e);
				}
			});
		};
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
		return () -> switchConfig.getUpdateClosedUserTimeSwitch() == SWITCH_ON;
	}
}
