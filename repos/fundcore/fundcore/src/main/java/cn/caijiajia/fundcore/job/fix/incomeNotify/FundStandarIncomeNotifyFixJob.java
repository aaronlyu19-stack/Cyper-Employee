package cn.caijiajia.fundcore.job.fix.incomeNotify;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通用的incomeNotify接口修复的job
 *
 * Created by huangshimin on 2022-08-31.
 */
@JobInfo
public class FundStandarIncomeNotifyFixJob extends FundcoreJobExecutor {

    @Autowired
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;


    @Override
    protected void executeInternal(String externalData) {

        IncomeNotify incomeNotify = JSONObject.parseObject(externalData, IncomeNotify.class);

        incomeNotifyServiceFactory.incomeNotify(incomeNotify);


    }
}
