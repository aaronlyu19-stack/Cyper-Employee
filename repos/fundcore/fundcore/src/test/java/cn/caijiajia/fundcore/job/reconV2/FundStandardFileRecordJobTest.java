package cn.caijiajia.fundcore.job.reconV2;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.reconv2.ReconInitiatorDto;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.reconciliation.htbank.HtbankRepayReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconForceScene;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Ignore
public class FundStandardFileRecordJobTest extends BaseTest {

    @Autowired
    private FundStandardFileRecordJob fundStandardFileRecordJob;

    @Autowired
    public HtbankRepayReconService htbankRepayReconService;

    @Test
    public void execute() throws InterruptedException {
        ReconInitiatorDto dto = new ReconInitiatorDto();
        dto.setBank("NJBANK");
        dto.setReconOrderDate("2023-08-25");
        dto.setReconType(ReconFileType.REPAY);
        dto.setThreadNum(1);
        dto.setMaxPeerCount(100);
        dto.setBatchSaveSize(1);
        dto.setForceScene(ReconForceScene.ALL);
        fundStandardFileRecordJob.execute(JSON.toJSONString(dto));
        Thread.sleep(1000000000);

    }

    @Test
    public void executeInternal() throws InterruptedException {
        String externalData = "20220904";
        Date date;
        DbKeyThreadlocalStore.setBankThreadLocal("HTBANK");
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        htbankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
        Thread.sleep(1000000000);
    }
}
