package cn.sunline.cls.own.batch.dataRecon.meituan.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.PReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 正常还款计划更新loan表
 *
 *
 */
public class PMeiTuanLoan extends PReconLoan {
    @Override
    public String getReconParter(){
        return FileReconEnum.MEITUAN.name();
    }

}
