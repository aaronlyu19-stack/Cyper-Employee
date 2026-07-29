package cn.sunline.cls.own.batch.dataRecon.zyxfbankv4.s1000;

import cn.sunline.cls.own.batch.dataRecon.common.UpdateFilegw;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 清表
 * @author gaomeiling
 *
 */
public class ZYXFBankV4UpdateFilegw extends UpdateFilegw {
	@Override
	public String getReconSource(){
		return FileReconEnum.ZYXFBANKV4.getInterfaceId();
	}

}
