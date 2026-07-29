package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author kite-maven-plugin
 * 数据迁移明细
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name="data_migrate_detail")
public class DataMigrateDetailEntity extends BaseEntity {

	@Basic
	@Column(name="task_id", nullable=false)
	private Long taskId;

	@Basic
	@Column(name="batch_no", nullable=false, length=36)
	private String batchNo;

	@Basic
	@Column(name="uid", nullable=true, length=36)
	private String uid;
		
	@Column(name="biz_key", nullable=false, length=50)
	@Basic
	private String bizKey;

	@Basic
	@Column(name="dynamic_fields", nullable=false, length=1000)
	private String dynamicFields;

	@Basic
	@Column(name="handle_status", nullable=true, length=20)
	private String handleStatus;

	@Basic
	@Column(name="comment", nullable=true, length=500)
	private String comment;
}