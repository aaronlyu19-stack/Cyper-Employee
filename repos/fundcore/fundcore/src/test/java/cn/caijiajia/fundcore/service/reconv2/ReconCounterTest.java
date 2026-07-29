package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Ignore
public class ReconCounterTest extends BaseTest {

    @Autowired
    private ReconCounter reconCounter;

    @Test
    public void testCounter() {
        Integer counter = reconCounter.getCounter(BankEnum.AIBANK.name(), new Date(), "asset_id");
        reconCounter.incr(BankEnum.AIBANK.name(), new Date(), "BUYBACK");
        System.out.println(counter);

    }

    @Test
    public void testRecord() {
       reconCounter.cacheCounterAssetId(BankEnum.AIBANK.name(), new Date(),"asset_id");
        System.out.println(JSONObject.toJSONString(reconCounter.getCounterAssetId(BankEnum.AIBANK.name(), new Date())));

    }
}
