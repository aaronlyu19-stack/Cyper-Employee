package cn.sunline.cls.own.batch.dataRecon.meituan.s1000;

import cn.sunline.cls.own.batch.dataRecon.common.UpdateFilegw;
import cn.sunline.cls.param.enums.FileReconEnum;
/**
 * 清表
 * @author gaomeiling
 *
 */
public class MeiTuanUpdateFilegw extends UpdateFilegw {
	@Override
	public String getReconSource(){
		return FileReconEnum.MEITUAN.getInterfaceId();
	}

}
