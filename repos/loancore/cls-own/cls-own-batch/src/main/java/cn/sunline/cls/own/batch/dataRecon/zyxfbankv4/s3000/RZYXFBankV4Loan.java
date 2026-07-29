package cn.sunline.cls.own.batch.dataRecon.zyxfbankv4.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.RReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 读取对账表里中原消金的计划信息
 *
 */
public class RZYXFBankV4Loan extends RReconLoan{

    @Override
    public String getReconParter(){
        return FileReconEnum.ZYXFBANKV4.name();
    }
}