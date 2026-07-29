package cn.caijiajia.fundcore.job.buyback.zxbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.file.standard.AbstractFundStandardFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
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
@JobInfo(jobName = "zxxwdBankBuyBackSumFileTransferJob")
public class ZxxwdBankBuyBackSumFileTransferJob extends AbstractFundStandardFileGenAndTransferJob {

//    @Autowired
//    private ZxBankBuyBackSumFileService zxBankBuyBackSumFileService;


//    @Override
//    protected void executeInternal(String externalData) {
//        Date date;
//        if (StringUtils.isNotBlank(externalData)) {
//            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
//        } else {
//            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
//        }
//        zxBankBuyBackSumFileService.generateFileUpload(DbKeyThreadlocalStore.getBankThreadLocal(), date);
//    }
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.BUYBACKFILE_SUM;
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZXXWDBANK.name());
        return externalData;
    }
}
