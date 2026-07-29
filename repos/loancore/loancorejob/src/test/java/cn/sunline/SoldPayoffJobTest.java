package cn.sunline;

import cn.sunline.batch.exectorJob.SoldPayoffJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/12/14.
 */
@Ignore
public class SoldPayoffJobTest extends BaseTest {

    @Autowired
    private SoldPayoffJob soldPayoffJob;

    @Test
    public void recoverClsOrderJob() {
        String externalData = "{\n" +
                "    \"bucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\n" +
                "    \"ossAccount\":\"bigdata\",\n" +
                "    \"filePath\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_loancore_sold_payoff\",\n" +
                "    \"fieldList\":\"order_no,sold_payoff_time\"\n" +
                "}";
        soldPayoffJob.execute(externalData);
    }
}
