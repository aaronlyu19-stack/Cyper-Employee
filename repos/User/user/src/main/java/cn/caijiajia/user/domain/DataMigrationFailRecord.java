package cn.caijiajia.user.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * 数据迁移失败记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "data_migration_fail_record")
public class DataMigrationFailRecord {

	@Id
	@Column(name = "id")
	private Long id;
	@Column(name = "task_name")
	private String jobNameAndTableName;
	@Column(name = "data_id")
	private String dataId;
}
