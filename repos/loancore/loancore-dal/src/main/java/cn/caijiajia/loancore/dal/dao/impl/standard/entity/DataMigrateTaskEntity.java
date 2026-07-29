package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

/**
 * @author kite-maven-plugin
 * 数据迁移任务
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "data_migrate_task")
public class DataMigrateTaskEntity extends BaseEntity {

	@Column(name = "data_source", nullable = false, length = 20)
	private String dataSource;

	@Column(name = "db_name", nullable = false, length = 50)
	private String dbName;

	@Column(name = "table_name", nullable = false, length = 30)
	private String tableName;

	@Column(name = "fileds", nullable = false, length = 1000)
	private String fileds;

	@Column(name = "handle_status", nullable = false, length = 20)
	private String handleStatus;

	@Temporal(value = TemporalType.TIMESTAMP)
	@Column(name = "handle_time", nullable = false)
	private Date handleTime;

	@Column(name = "total_number", nullable = true)
	private Integer totalNumber;

	@Column(name = "comment", nullable = true, length = 500)
	private String comment;

	@Column(name = "task_type", nullable = true, length = 20)
	private String taskType;

}