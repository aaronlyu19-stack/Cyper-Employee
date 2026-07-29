package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.job.DataMigrationIdProductionJob;

/**
 * 数据迁移实现
 */
public interface DataMigrationHandler {
	/**
	 * 数据迁移
	 *
	 * @param dto 数据id对象
	 */
	void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto);
}
