package cn.sunline.cls.own.facility.compen;

import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;

import java.util.Date;

public class GlobalManagementServiceMock implements SystemStatusService {
	private SystemStatus status;
	
	/**
	 * 设定系统日期状态
	 * @param bizDate 业务日期
	 * @param batchDate 批量日期
	 * @param lastBatchDate 上个批量日期
	 */
	public void setSystemStatus(Date bizDate, Date batchDate, Date lastBatchDate){
		this.status = new SystemStatus(bizDate, batchDate, lastBatchDate);
	}
	
//	/**
//	 * 设定系统状态日期，业务日期为批量日期+1，上个批量日期为批量日期+1
//	 * @param batchDate 批量日期
//	 */
//	public void setSystemStatus(Date batchDate){
//		this.status = new SystemStatus(KC.date.addDays(batchDate, 1), batchDate, KC.date.addDays(batchDate, -1));
//	}


	public void setStatus(SystemStatus status) {
		this.status = status;
	}

	@Override
	public SystemStatus getSystemStatus(String org) {
		return status;
	}

	@Override
	public SystemStatus getSystemStatus() {
		return status;
	}

	@Override
	public String clearCache() {
		return null;
	}



}