package cn.caijiajia.user.channeluser.migration.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import cn.caijiajia.user.channeluser.migration.service.ChannelUserMigrationService;
import cn.caijiajia.user.channeluser.migration.service.OssStreamReaderResumeService;
import cn.caijiajia.user.zhx.service.ZhxUserOssService;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 渠道用户历史数据迁移Job
 * <p>
 * 从OSS读取uid和channel的映射关系,将user_registry表中的数据迁移到channel_user表
 *
 * @author : claude
 * @date : 2025/10/29
 */
@JobInfo
@Slf4j
@RequiredArgsConstructor
public class ChannelUserMigrationJob extends cn.caijiajia.schedulerplus.client.JobExecutor {

	@Autowired
	private ZhxUserOssService zhxUserOssService;

	@Autowired
	private OssStreamReaderResumeService ossStreamReaderResumeService;

	@Autowired
	private ChannelUserMigrationService migrationService;

	@Autowired
	private SwitchConfig switchConfig;

	@Override
	public JobResult execute(ShardingContext shardingContext, String externalData) {
		try {
			// 1. 解析配置
			MigrationJobConfig jobConfig = parseConfig(shardingContext, externalData);
			log.info("[迁移Job] 开始执行: config={}", JSON.toJSONString(jobConfig));

			// 2. 检查开关
			if (!Objects.equals(switchConfig.getChannelUserMigrationSwitch(), 1)) {
				log.info("[迁移Job] 开关未开启,直接返回");
				return new JobResult(JobCodeMessages.SUCCESS_CODE, "开关未开启");
			}

			// 3. 获取OSS文件列表
			List<OSSObjectSummary> allFiles = getOssFiles(jobConfig);
			if (CollectionUtils.isEmpty(allFiles)) {
				log.warn("[迁移Job] 未找到OSS文件: bucketName={}, prefix={}",
						jobConfig.getBucketName(), jobConfig.getFilePathPrefix());
				return new JobResult(JobCodeMessages.SUCCESS_CODE, "未找到OSS文件");
			}

			// 4. 分片处理
			List<OSSObjectSummary> shardingFiles = getShardingFiles(allFiles, jobConfig);
			log.info("[迁移Job] 分片后文件数: total={}, sharding={}, files={}",
					allFiles.size(), shardingFiles.size(),
					shardingFiles.stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));

			// 5. 处理每个文件
			long processedCount = 0;
			for (OSSObjectSummary file : shardingFiles) {
				processedCount += processFile(file, jobConfig);
				if (processedCount >= jobConfig.getMaxLinesPerExecution()) {
					break;
				}
			}

			log.info("[迁移Job] 本次处理完成: processedCount={}", processedCount);
			return new JobResult(JobCodeMessages.SUCCESS_CODE, "执行成功");

		} catch (Exception e) {
			log.error("[迁移Job] 执行失败", e);
			return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
					String.format("执行失败: %s", e.getMessage()));
		}
	}

	/**
	 * 解析Job配置参数
	 * <p>
	 * 从外部参数JSON字符串中解析配置，并校验必填参数。
	 * 如果分片上下文存在，则设置分片信息，否则默认为单机模式(分片总数=1,分片编号=0)。
	 *
	 * @param shardingContext 分片上下文(可能为null)
	 * @param externalData    外部参数JSON字符串
	 * @return 解析后的配置对象
	 * @throws IllegalArgumentException 如果必填参数缺失或格式错误
	 */
	private MigrationJobConfig parseConfig(ShardingContext shardingContext, String externalData) {
		MigrationJobConfig config = JSON.parseObject(externalData, MigrationJobConfig.class);
		if (config == null) {
			throw new IllegalArgumentException("外部参数不能为空");
		}

		// 校验必填参数
		if (StringUtils.isBlank(config.getBucketName())) {
			throw new IllegalArgumentException("bucketName不能为空");
		}
		if (StringUtils.isBlank(config.getFilePathPrefix())) {
			throw new IllegalArgumentException("filePathPrefix不能为空");
		}

		// 设置分片信息
		if (Objects.nonNull(shardingContext)) {
			config.setShardingTotal(ObjectUtils.defaultIfNull(shardingContext.getShardingTotal(), 1));
			config.setShardingItem(ObjectUtils.defaultIfNull(shardingContext.getShardingItem(), 0));
		} else {
			config.setShardingTotal(1);
			config.setShardingItem(0);
		}
		if (config.getMaxLinesPerExecution() == null) {
			config.setMaxLinesPerExecution(10000);
		}

		return config;
	}

	/**
	 * 获取OSS文件列表
	 * <p>
	 * 根据配置的bucket和文件路径前缀，从OSS中获取所有匹配的文件。
	 *
	 * @param jobConfig Job配置，包含bucketName、filePathPrefix和account信息
	 * @return OSS文件摘要列表，如果未找到文件则返回空列表
	 */
	private List<OSSObjectSummary> getOssFiles(MigrationJobConfig jobConfig) {
		String bucketName = jobConfig.getBucketName();
		String filePath = jobConfig.getFilePathPrefix();
		String account = jobConfig.getAccount();

		List<OSSObjectSummary> summaries = zhxUserOssService.listObjects(bucketName, filePath, account);
		if (CollectionUtils.isEmpty(summaries)) {
			log.warn("[迁移Job] 找不到指定数据文件: bucketName={}, filePath={}", bucketName, filePath);
			return new ArrayList<>();
		}

		return summaries;
	}

	/**
	 * 分片处理文件列表
	 * <p>
	 * 根据文件名的hashCode对文件进行分片，确保每个分片处理不同的文件集合。
	 * 使用 (hashCode & Integer.MAX_VALUE) 确保结果为非负数，避免负数取模导致的分片不均匀问题。
	 *
	 * @param allFiles  所有文件列表
	 * @param jobConfig Job配置，包含分片总数和当前分片编号
	 * @return 当前分片应该处理的文件列表
	 */
	private List<OSSObjectSummary> getShardingFiles(List<OSSObjectSummary> allFiles, MigrationJobConfig jobConfig) {
		if (jobConfig.getShardingTotal() <= 1) {
			return allFiles;
		}

		int shardingItem = jobConfig.getShardingItem();
		int shardingTotal = jobConfig.getShardingTotal();

		return allFiles.stream()
				.filter(file -> Math.abs(file.getKey().hashCode() % shardingTotal) == shardingItem)
				.collect(Collectors.toList());
	}

	/**
	 * 处理单个OSS文件
	 * <p>
	 * 调用OssStreamReaderService流式读取文件，逐行处理。
	 * 处理器使用migrationService的processLine方法处理每一行数据。
	 * 通过migrationService的isSwitchOn方法动态检查开关状态。
	 *
	 * @param file      OSS文件摘要对象
	 * @param jobConfig Job配置
	 * @throws RuntimeException 如果文件处理失败
	 * @return 处理的行数
	 */
	private long processFile(OSSObjectSummary file, MigrationJobConfig jobConfig) {
		String fileKey = file.getKey();
		log.info("[迁移Job] 开始处理文件: fileKey={}", fileKey);
		try {
			return ossStreamReaderResumeService.processFileByLine(
					jobConfig,
					fileKey,
					(line) -> migrationService.processLine(line, fileKey),
					migrationService::isSwitchOn
			);
		} catch (Exception e) {
			log.error("[迁移Job] 文件处理失败: fileKey={}", fileKey, e);
			throw new RuntimeException("文件处理失败", e);
		}
	}
}
