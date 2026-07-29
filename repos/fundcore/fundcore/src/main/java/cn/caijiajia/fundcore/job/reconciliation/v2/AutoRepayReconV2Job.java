package cn.caijiajia.fundcore.job.reconciliation.v2;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundrecon.job.RepayReconV2Job;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 自动还款结果对账
 *
 * @Author wangjingyuan
 * @Date 2020/9/7 5:36 下午
 * @Version 1.0
 **/
@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoRepayReconV2Job extends RepayReconV2Job {
}
