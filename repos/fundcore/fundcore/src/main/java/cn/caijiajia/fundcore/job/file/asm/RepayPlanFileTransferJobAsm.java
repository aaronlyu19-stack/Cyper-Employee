package cn.caijiajia.fundcore.job.file.asm;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 还款计划文件传输通用Job类，相当于模版，asm根据资方生成class并注册
 *
 * @author wangyue
 */
@AutoGenerate(autoDateSource = true)
@JobInfo
public class RepayPlanFileTransferJobAsm extends AbstractFileTransferJobAsm {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYPLAN;
    }

}
