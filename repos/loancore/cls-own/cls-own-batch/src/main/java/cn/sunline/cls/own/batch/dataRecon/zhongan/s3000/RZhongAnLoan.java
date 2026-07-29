package cn.sunline.cls.own.batch.dataRecon.zhongan.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.RReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 读取对账表里中原消金的计划信息
 *
 */
public class RZhongAnLoan extends RReconLoan{

    @Override
    public String getReconParter(){
        return FileReconEnum.ZHONGANFENRUN.name();
    }
}