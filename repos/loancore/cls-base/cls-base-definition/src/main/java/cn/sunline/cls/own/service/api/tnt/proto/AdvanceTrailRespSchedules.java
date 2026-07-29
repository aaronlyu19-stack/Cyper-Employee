/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.TrialScheduleItem;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更试算公共响应体还款计划列表
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class AdvanceTrailRespSchedules extends AdvanceTrailResp {
	private static final long serialVersionUID = 1L;
	/*
	 * 新还款计划
	 */
	@JsonProperty
	protected List<TrialScheduleItem> newScheduleList;

	public List<TrialScheduleItem> getNewScheduleList() {
		return newScheduleList;
	}

	public void setNewScheduleList(List<TrialScheduleItem> newScheduleList) {
		this.newScheduleList = newScheduleList;
	}

}
