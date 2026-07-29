package cn.caijiajia.fundcore.job.file.zybank;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.ZyBankFileUploadService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "zybankUploadDbhtJob")
public class ZybankUploadDbhtJob extends FundcoreJobExecutor {

    @Autowired
    protected ZyBankFileUploadService zyBankFileUploadService;

    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            if(externalData.contains(",")){
                String[] orderList = externalData.split(",");
                for(String order:orderList){
                    zyBankFileUploadService.reFileUpLoadByOrder(order);
                }
                return;
            }else {
                if (externalData.contains("#")) {
                    String[] dateList = externalData.split("#");
                    Date start = DateUtils.stringToDate(dateList[0], "yyyyMMdd");
                    Date end = DateUtils.stringToDate(dateList[1], "yyyyMMdd");
                    zyBankFileUploadService.uploadDbhtFile(start, end);
                    return;
                } else {
                    startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
                }
            }
        } else {
            startDt = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        zyBankFileUploadService.uploadDbhtFile(startDt);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYBANK.name());
        return externalData;
    }
}