package cn.caijiajia.user.job;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.dao.DataMigrationFailRecordDao;
import cn.caijiajia.user.domain.DataMigrationFailRecord;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;


/**
 * 数据迁移失败重试
 */
@JobInfo(jobName = "retryDataMigrationFailIdJob")
@Slf4j
public class RetryDataMigrationFailIdJob extends JobExecutor {
	@Autowired
	private DataMigrationFailRecordDao dataMigrationFailRecordDao;
	@Resource(name = "asyncRabbitTemplate")
	private CjjRabbitTemplate rabbitTemplate;
	@Autowired
	private DistributedLock distributedLock;

	@Override
	public JobResult execute(String externalData) {
		log.info("RetryDataMigrationFailIdJob 参数为：{}", externalData);
		JSONObject externalDataJsonObject = JSONObject.parseObject(externalData);
		// id结束位置
		Integer endId = externalDataJsonObject.getInteger("endId");
		// 每次查多少条
		Integer limit = externalDataJsonObject.getInteger("limit");
		// 任务名
		String jobName = externalDataJsonObject.getString("jobName");
		// 表名
		String tableName = externalDataJsonObject.getString("tableName");
		boolean lock = false;
		String lockKey = String.format("user:retryDataMigrationFailIdJobLock:%s:%s", jobName, tableName);
		try {
			// 加个分布式锁，避免不小心配置了分片任务。
			lock = distributedLock.tryLock(lockKey);
			if (!lock) {
				return JobResult.fail("获取分布式锁失败");
			}
			List<DataMigrationFailRecord> all = dataMigrationFailRecordDao.getALL(endId, jobName + ":" + tableName, limit);
			for (DataMigrationFailRecord dataMigrationFailRecord : all) {
				// 将数据发送到mq
				DataMigrationIdProductionJob.DataMigrationIdDto dto = new DataMigrationIdProductionJob.DataMigrationIdDto();
				dto.setJobName(jobName);
				dto.setTableName(tableName);
				dto.setId(new Long(dataMigrationFailRecord.getDataId()));
				rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_USER_DATA_MIGRATION_ID, null, dto);
				dataMigrationFailRecordDao.deleteById(dataMigrationFailRecord.getId());
			}
			return JobResult.success();
		} finally {
			if (lock) {
				distributedLock.unlock(lockKey);
			}
		}
	}
}
