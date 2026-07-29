package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.esign.common.EsignRechargeSignHandler;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;

/**
 * 合同回灌Job（新）
 * <p>
 * 参数格式 [yyyyMMdd[,true|false]]
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 3:14 下午
 * @Version 1.0
 **/
public class EsignRechargeSignNewJob extends FundcoreJobExecutor {

    @Autowired
    private EsignRechargeSignHandler esignRechargeSignHandler;


    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        Boolean checkOrders = true;
        if (StringUtils.isNotEmpty(externalData)) {
            ArrayList<String> strings = Lists.newArrayList(Splitter.on("|").split(externalData));
            startDt = DateUtils.stringToDate(strings.get(0), "yyyyMMdd");
            checkOrders = strings.size() < 2 ? true : Boolean.valueOf(strings.get(1));
        } else {
            startDt = DateTime.now().plusDays(-1).toDate();
        }
        esignRechargeSignHandler.handle(startDt, checkOrders);
    }
}
