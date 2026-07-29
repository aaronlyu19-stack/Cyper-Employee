package cn.sunline.cls.own.batch.dataRecon.zhongan.s3000;

import cn.sunline.cls.own.batch.dataRecon.common.PReconLoan;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * 正常还款计划更新loan表
 *
 *
 */
public class PZhongAnLoan extends PReconLoan {
    @Override
    public String getReconParter(){
        return FileReconEnum.ZHONGANFENRUN.name();
    }

}
