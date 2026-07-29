package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bankgateway.common.req.FileGwFileMoveNotifyReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

public class FundStandFileNotifyServiceTest extends BaseTest {

    @Autowired
    private FundStandFileNotifyService fundStandFileNotifyService;


    @Test

    public void testReceiveFileMoveNotify() {
        FileGwFileMoveNotifyReq notifyReq = new FileGwFileMoveNotifyReq();
        notifyReq.setFileMoveType("CERT");
        notifyReq.setBank("NCBANK");
        notifyReq.setBizDate(DateUtils.stringToDate("20250717", DateStyle.YYYYMMDD));
        notifyReq.setDstPath("CERT_NCBANK/SETTLE/20250717/NCBANKLE2025040900000000000111_2013.pdf");
        DbKeyThreadlocalStore.setBankThreadLocal(notifyReq.getBank());
        fundStandFileNotifyService.receiveFileMoveNotify(notifyReq);
    }
}