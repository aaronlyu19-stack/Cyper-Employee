package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.repay.compensatory.PushCompensatoryService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author  :  MAJC
 * @create  :  2022/10/28
 * @Description: 通用推送代偿job
 */
@JobInfo(jobName = "commonPushCompensatoryJob")
public class CommonPushCompensatoryJob extends FundcoreJobExecutor {


    @Autowired
    private PushCompensatoryService pushCompensatoryService;

    @Override
    protected void executeInternal(String externalData) {
        SendCompensatoryBo sendCompensatoryBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), SendCompensatoryBo.class);
        Date startDt;
        if (Strings.isNotEmpty(sendCompensatoryBo.getExecDateStr())) {
            startDt = DateUtils.stringToDate(sendCompensatoryBo.getExecDateStr(), "yyyyMMdd");
        } else {
            startDt = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        sendCompensatoryBo.setExecDate(startDt);
        DbKeyThreadlocalStore.setBankThreadLocal(sendCompensatoryBo.getBank());
        pushCompensatoryService.pushCompensatory(sendCompensatoryBo);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SPDBANK.name());
        return externalData;

    }
}
