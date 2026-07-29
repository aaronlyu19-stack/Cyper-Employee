package cn.caijiajia.fundcore.job.esign.asm;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 合同回灌通用Job类，相当于模版，asm根据资方生成class并注册
 *
 * @author wangyue
 */
@AutoGenerate(autoDateSource = true)
@JobInfo
public class EsignRechargeSignNewJobAsm extends AbstractEsignRechargeSignNewJobAsm {
}
