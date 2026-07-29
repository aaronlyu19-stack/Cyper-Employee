package cn.sunline.cls.own.batch.dataRecon.haier.s1000;

import cn.sunline.cls.own.batch.dataRecon.common.UpdateFilegw;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 清表
 * @author gaomeiling
 *
 */
public class HaierCFCUpdateFilegw extends UpdateFilegw {
	@Override
	public String getReconSource(){
		return FileReconEnum.HAIERCFC.getInterfaceId();
	}

}
