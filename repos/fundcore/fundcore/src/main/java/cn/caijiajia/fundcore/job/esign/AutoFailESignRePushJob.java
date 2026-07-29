package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @Description: 失败订单推送esign
 * eSignConfigAnalysisService.getTmplCodeInfo(bank+".REPUSH_FAIL")
 * @Author: zhanghua
 * @Date: 2021/6/10
 */

@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoFailESignRePushJob extends OrderFailESignRePushJob {

}
