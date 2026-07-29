package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@AutoGenerate(autoDateSource = true)
@JobInfo(jobName = "esignRechargeJob")
public class esignRechargeJob extends BaseEsignRechargeSignJob{
}
