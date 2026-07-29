package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @Description: 重新推送成功的订单
 * 获取配置 eSignConfigs.getESignMappings().get(bank)
 * @Author: zhanghua
 * @Date: 2021/6/10
 */

@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoSuccessESignRePushJob extends ESignRePushJob {

}
