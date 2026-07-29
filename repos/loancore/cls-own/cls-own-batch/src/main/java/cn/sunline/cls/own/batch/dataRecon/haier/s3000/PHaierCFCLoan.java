package cn.sunline.cls.own.batch.dataRecon.haier.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.PReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 正常还款计划更新loan表
 *
 *
 */
public class PHaierCFCLoan extends PReconLoan {
    @Override
    public String getReconParter(){
        return FileReconEnum.HAIERCFC.name();
    }

}
