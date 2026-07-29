package cn.caijiajia.loancore.dal.dao.domain;

import lombok.*;

import java.time.LocalDateTime;

/**
 * @author kite-maven-plugin
 * 数据迁移任务
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataMigrateTaskDO extends BaseDO{
		
	private String dataSource;
		
	private String dbName;
		
	private String tableName;
		
	private String fileds;
		
	private String handleStatus;
		
	private LocalDateTime handleTime;
		
	private Integer totalNumber;
		
	private String comment;
		
	private String taskType;
}