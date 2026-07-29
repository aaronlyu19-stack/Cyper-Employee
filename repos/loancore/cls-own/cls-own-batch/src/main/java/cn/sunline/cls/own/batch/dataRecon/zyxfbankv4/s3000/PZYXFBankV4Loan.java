package cn.sunline.cls.own.batch.dataRecon.zyxfbankv4.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.PReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 正常还款计划更新loan表
 *
 *
 */
public class PZYXFBankV4Loan extends PReconLoan {
    @Override
    public String getReconParter(){
        return FileReconEnum.ZYXFBANKV4.name();
    }

}
