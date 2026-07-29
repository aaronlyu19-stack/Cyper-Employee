package cn.caijiajia.loancore.dal.dao.domain;

import lombok.*;

/**
 * @author
 * 数据迁移明细
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataMigrateDetailDO extends BaseDO{
		
	private Long taskId;
		
	private String batchNo;
		
	private String uid;
		
	private String bizKey;
		
	private String dynamicFields;
		
	private String handleStatus;
		
	private String comment;

}