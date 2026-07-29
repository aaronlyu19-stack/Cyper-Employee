package cn.sunline.cls.own.batch.dataRecon.meituan.s1000;

import cn.sunline.cls.own.batch.dataRecon.common.PFilegw;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 *日终文件入库
 *
 *
 */
public class MeiTuanPFilegw extends PFilegw {
	@Override
	public String getReconParter(){

		return FileReconEnum.MEITUAN.name();
	}
}
