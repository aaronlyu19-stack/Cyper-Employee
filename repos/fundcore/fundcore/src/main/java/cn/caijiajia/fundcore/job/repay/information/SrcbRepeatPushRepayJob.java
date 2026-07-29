package cn.caijiajia.fundcore.job.repay.information;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.srcb.SrcbMissPushRepayService;
import cn.caijiajia.fundcore.service.fundcore.batch.srcb.SrcbRepeatPushRepayService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "srcbRepeatPushRepayJob")
public class SrcbRepeatPushRepayJob extends FundcoreJobExecutor {
    @Autowired
    public SrcbRepeatPushRepayService srcbRepeatPushRepayService;
    @Autowired
    public SrcbMissPushRepayService srcbMissPushRepayService;
    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            if(externalData.contains(",")) {
                String[] dateStrs = externalData.split(",");
                for(String dateStr:dateStrs){
                    date = DateUtils.stringToDate(dateStr, DateStyle.YYYYMMDD);
                    srcbRepeatPushRepayService.execute(date);
                }
            }else{
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
                srcbRepeatPushRepayService.execute(date);
            }
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
            srcbMissPushRepayService.execute(date);
        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.toString());
        return externalData;
    }
}
