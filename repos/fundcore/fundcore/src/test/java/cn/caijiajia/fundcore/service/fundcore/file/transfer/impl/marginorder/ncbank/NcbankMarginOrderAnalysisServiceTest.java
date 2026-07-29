package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder.ncbank;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Ignore
public class NcbankMarginOrderAnalysisServiceTest extends BaseTest {

    @Autowired
    private NcbankMarginOrderAnalysisService ncbankMarginOrderAnalysisService;

    @Test
    public void testGetMarginOrders() {
        DbKeyThreadlocalStore.setBankThreadLocal("NCBANK");
        ncbankMarginOrderAnalysisService.getMarginOrders(DateUtils.addDay(new Date(), -1));
    }
}
