package cn.caijiajia.user.job;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.user.common.constant.UserConstants;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.annotation.Resource;
import java.util.List;

/**
 * 数据迁移时，将id挨个发送到mq里
 */
@JobInfo(jobName = "dataMigrationIdProductionJob")
@Slf4j
public class DataMigrationIdProductionJob extends JobExecutor {

	@Resource(name = "userRedisClient")
	private RedisClient redisClient;

	@Autowired
	private JdbcTemplate userJdbcTemplate;

	@Resource(name = "asyncRabbitTemplate")
	private CjjRabbitTemplate rabbitTemplate;

	@Autowired
	private DistributedLock distributedLock;

	@Override
	public JobResult execute(String externalData) {
		log.info("DataMigrationIdProductionJob 参数为：{}", externalData);
		JSONObject externalDataJsonObject = JSONObject.parseObject(externalData);
		// id开始
		Long startId = externalDataJsonObject.getLong("startId");
		// 每次查多少条
		Integer limit = externalDataJsonObject.getInteger("limit");
		// 表名
		String tableName = externalDataJsonObject.getString("tableName");
		// 任务名
		String jobName = externalDataJsonObject.getString("jobName");

		boolean lock = false;
		String lockKey = String.format("user:dataMigrationIdProLock:%s:%s", jobName, tableName);
		try {
			// 加个分布式锁，避免不小心配置了分片任务。
			lock = distributedLock.tryLock(lockKey);
			if (!lock) {
				return JobResult.fail("获取分布式锁失败");
			}

			// 读取缓存中的id
			String redisKey = String.format("user:dataMigrationIdPro:%s:%s", jobName, tableName);
			String cacheStartId = redisClient.get(redisKey);
			if (cacheStartId != null) {
				log.info("任务：{}，表名：{}，缓存中id为：{}", jobName, tableName, cacheStartId);
				startId = Long.parseLong(cacheStartId);
			} else {
				log.info("任务：{}，表名：{}，缓存中id不存在，取的入参进行初始化", jobName, tableName);
			}

			// 组装sql，并查询。
			String sqlFormat = " select id from %s where id > %s order by id limit %s ";
			String sql = String.format(sqlFormat, tableName, startId, limit);
			List<Long> ids = userJdbcTemplate.queryForList(sql, Long.class);
			ids.sort(Long::compareTo);

			for (Long id : ids) {
				// 将数据发送到mq
				DataMigrationIdDto dto = new DataMigrationIdDto();
				dto.setJobName(jobName);
				dto.setTableName(tableName);
				dto.setId(id);
				rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_USER_DATA_MIGRATION_ID, null, dto);
				// 更新id最大值。
				redisClient.set(redisKey, id.toString());
			}
		} finally {
			if (lock) {
				distributedLock.unlock(lockKey);
			}
		}

		return JobResult.success();
	}

	/**
	 * 数据迁移时的dto对象
	 */
	@Data
	public static class DataMigrationIdDto {
		private String jobName;
		private String tableName;
		private Long id;
	}

}
