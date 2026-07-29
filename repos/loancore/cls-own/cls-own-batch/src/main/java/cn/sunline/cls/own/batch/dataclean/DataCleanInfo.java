package cn.sunline.cls.own.batch.dataclean;

import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;

/**
 * 入账处理数据集合
 * 
 * @author yuyang
 */
public class DataCleanInfo {
	
	private CarrierMigrateLockDirtyUids carrierMigrateLockDirtyUids;
	
	private String createBy;

	public CarrierMigrateLockDirtyUids getCarrierMigrateLockDirtyUids() {
		return carrierMigrateLockDirtyUids;
	}

	public void setCarrierMigrateLockDirtyUids(CarrierMigrateLockDirtyUids carrierMigrateLockDirtyUids) {
		this.carrierMigrateLockDirtyUids = carrierMigrateLockDirtyUids;
	}

	public String getCreateBy() {
		return createBy;
	}

	public void setCreateBy(String createBy) {
		this.createBy = createBy;
	}
}
