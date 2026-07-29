package cn.caijiajia.user.channeluser.migration.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import cn.caijiajia.user.channeluser.migration.service.OssStreamReaderResumeService;
import cn.caijiajia.user.zhx.service.ZhxUserOssService;
import com.alibaba.fastjson.JSON;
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
 * OSS迁移Job抽象类
 */
@Slf4j
public abstract class OssMigrationJob extends cn.caijiajia.schedulerplus.client.JobExecutor {

	@Autowired
	private ZhxUserOssService zhxUserOssService;

	@Autowired
	private OssStreamReaderResumeService ossStreamReaderResumeService;

	/**
	 * Job执行入口方法
	 * <p>
	 * 执行流程：
	 * <ol>
	 *   <li>解析外部参数和分片信息</li>
	 *   <li>从OSS获取文件列表</li>
	 *   <li>根据分片规则过滤出当前分片需要处理的文件</li>
	 *   <li>逐个处理文件,直到达到单次最大处理行数</li>
	 * </ol>
	 *
	 * @param shardingContext 分片上下文,包含分片总数和当前分片编号
	 * @param externalData    外部参数JSON字符串
	 * @return Job执行结果
	 */
	@Override
	public JobResult execute(ShardingContext shardingContext, String externalData) {
		try {
			// 1. 解析配置
			MigrationJobConfig jobConfig = parseConfig(shardingContext, externalData);
			log.info("[{}] 开始执行: config={}", getJobLogPrefix(jobConfig), JSON.toJSONString(jobConfig));

			// 2. 获取OSS文件列表
			List<OSSObjectSummary> allFiles = getOssFiles(jobConfig);
			if (CollectionUtils.isEmpty(allFiles)) {
				log.warn("[{}] 未找到OSS文件: bucketName={}, prefix={}",
						getJobLogPrefix(jobConfig), jobConfig.getBucketName(), jobConfig.getFilePathPrefix());
				return new JobResult(JobCodeMessages.SUCCESS_CODE, "未找到OSS文件");
			}

			// 3. 分片处理
			List<OSSObjectSummary> shardingFiles = getShardingFiles(allFiles, jobConfig);
			log.info("[{}] 分片后文件数: total={}, sharding={}, files={}",
					getJobLogPrefix(jobConfig), allFiles.size(), shardingFiles.size(),
					shardingFiles.stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));

			// 4. 处理每个文件
			long processedCount = 0;
			for (OSSObjectSummary file : shardingFiles) {
				processedCount += processFile(file, jobConfig);
				if (processedCount >= jobConfig.getMaxLinesPerExecution()) {
					break;
				}
			}

			log.info("[{}] 本次处理完成: processedCount={}", getJobLogPrefix(jobConfig), processedCount);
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
	 * <p>
	 * 参数校验规则：
	 * <ul>
	 *   <li>bucketName不能为空</li>
	 *   <li>filePathPrefix不能为空</li>
	 *   <li>maxLinesPerExecution为null时默认设置为10000</li>
	 * </ul>
	 *
	 * @param shardingContext 分片上下文(可能为null)
	 * @param externalData    外部参数JSON字符串
	 * @return 解析后的配置对象
	 * @throws IllegalArgumentException 如果必填参数缺失或格式错误
	 */
	protected MigrationJobConfig parseConfig(ShardingContext shardingContext, String externalData) {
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
	protected List<OSSObjectSummary> getOssFiles(MigrationJobConfig jobConfig) {
		String bucketName = jobConfig.getBucketName();
		String filePath = jobConfig.getFilePathPrefix();
		String account = jobConfig.getAccount();

		List<OSSObjectSummary> summaries = zhxUserOssService.listObjects(bucketName, filePath, account);
		if (CollectionUtils.isEmpty(summaries)) {
			log.warn("[迁移Job] 找不到指定OSS文件: bucketName={}, filePath={}", bucketName, filePath);
			return new ArrayList<>();
		}

		return summaries;
	}

	/**
	 * 分片处理文件列表
	 * <p>
	 * 根据文件名的hashCode对文件进行分片，确保每个分片处理不同的文件集合。
	 * 使用Math.abs确保hashCode为非负数，避免负数取模导致的分片不均匀问题。
	 * <p>
	 * 分片算法：hashCode(fileKey) % shardingTotal == shardingItem
	 * <p>
	 * 注意：当shardingTotal<=1时，不进行分片，返回所有文件
	 *
	 * @param allFiles  所有文件列表
	 * @param jobConfig Job配置，包含分片总数和当前分片编号
	 * @return 当前分片应该处理的文件列表
	 */
	protected List<OSSObjectSummary> getShardingFiles(List<OSSObjectSummary> allFiles, MigrationJobConfig jobConfig) {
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
	 * 调用OssStreamReaderResumeService流式读取文件，逐行处理。
	 * 通过子类提供的LineProcessor和SwitchProcessor完成具体的处理逻辑和开关检查。
	 * <p>
	 * 处理特性：
	 * <ul>
	 *   <li>支持断点续传，从上次中断位置继续</li>
	 *   <li>支持开关动态控制，开关关闭时停止处理</li>
	 *   <li>限制单次最大处理行数，避免执行时间过长</li>
	 * </ul>
	 *
	 * @param file      OSS文件摘要对象
	 * @param jobConfig Job配置
	 * @return 本次处理的行数
	 * @throws RuntimeException 如果文件处理失败
	 */
	protected long processFile(OSSObjectSummary file, MigrationJobConfig jobConfig) {
		String fileKey = file.getKey();
		log.info("[{}] 开始处理文件: fileKey={}", getJobLogPrefix(jobConfig), fileKey);
		try {
			OssStreamReaderResumeService.LineProcessor lineProcessor = getLineProcessor(jobConfig);
			OssStreamReaderResumeService.SwitchProcessor switchProcessor = getSwitchProcessor(jobConfig);
			return ossStreamReaderResumeService.processFileByLine(
					jobConfig,
					fileKey,
					lineProcessor,
					switchProcessor
			);
		} catch (Exception e) {
			log.error("[{}] 文件处理失败: fileKey={}", getJobLogPrefix(jobConfig), fileKey, e);
			throw new RuntimeException("文件处理失败", e);
		}
	}

	/**
	 * 获取行处理器
	 * <p>
	 * 子类实现此方法，返回具体的行处理逻辑。
	 * 处理器会被用于处理OSS文件中的每一行数据。
	 *
	 * @param jobConfig Job配置
	 * @return 行处理器实例
	 */
	protected abstract OssStreamReaderResumeService.LineProcessor getLineProcessor(MigrationJobConfig jobConfig);

	/**
	 * 获取开关检查处理器
	 * <p>
	 * 子类实现此方法，返回开关检查逻辑。
	 * 处理器会在处理每一行前被调用，用于动态控制是否继续处理。
	 *
	 * @param jobConfig Job配置
	 * @return 开关检查处理器实例
	 */
	protected abstract OssStreamReaderResumeService.SwitchProcessor getSwitchProcessor(MigrationJobConfig jobConfig);

	/**
	 * 获取Job日志前缀
	 * <p>
	 * 子类可以重写此方法自定义日志前缀，默认使用jobName或"迁移Job"
	 *
	 * @param jobConfig Job配置
	 * @return 日志前缀字符串
	 */
	protected String getJobLogPrefix(MigrationJobConfig jobConfig) {
		return StringUtils.isNotBlank(jobConfig.getJobName()) ? jobConfig.getJobName() : "迁移Job";
	}

}
