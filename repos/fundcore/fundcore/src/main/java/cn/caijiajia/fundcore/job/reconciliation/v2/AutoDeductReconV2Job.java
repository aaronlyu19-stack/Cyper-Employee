package cn.caijiajia.fundcore.job.reconciliation.v2;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundrecon.job.DeductReconV2Job;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 自动扣款对账
 *
 * @Author wangjingyuan
 * @Date 2020/9/7 5:37 下午
 * @Version 1.0
 **/
@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoDeductReconV2Job extends DeductReconV2Job {

}
