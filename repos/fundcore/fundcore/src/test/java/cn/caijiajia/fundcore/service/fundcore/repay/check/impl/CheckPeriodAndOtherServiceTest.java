package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class CheckPeriodAndOtherServiceTest extends BaseMockTest {
    @InjectMocks
    private CheckPeriodAndOtherService checkPeriodAndOtherService;

    @Test
    public void testCheckRepayNoConfig() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);

        List<String> checkItems = Lists.newArrayList(RepayCheckEnum.NOT_PERIOD_MIX.toString());
        checkPeriodAndOtherService.checkRepay("XISHBANK", new ArrayList<>(), stagePlans, null, new HashMap<>(),new RepayReq());
        Mockito.verify(configs, Mockito.times(0)).getFundcoreRepayGracePeriod();
    }

    @Test
    public void testCheckRepayPase() {

        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -4));

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setRepayDate(DateUtils.addDay(new Date(), -5));
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan, stagePlan1);

        List<String> checkItems = Lists.newArrayList(RepayCheckEnum.NOT_PERIOD_MIX.toString());

        checkPeriodAndOtherService.checkRepay("XISHBANK", checkItems, stagePlans, null, new HashMap<>(),new RepayReq());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
    }

    @Test(expected = CjjClientException.class)
    public void testCheckRepayNotPase() {

        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 2);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -1));
        stagePlan.setFund("XISHBANK");

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setRepayDate(DateFormatUtil.parse("yyyy-MM-dd", DateFormatUtil.formatDateTime("yyyy-MM-dd", DateUtils.addDay(new Date(), -3))));
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan, stagePlan1);

        List<String> checkItems = Lists.newArrayList(RepayCheckEnum.NOT_PERIOD_MIX.toString());

        checkPeriodAndOtherService.checkRepay("XISHBANK", checkItems, stagePlans, null, new HashMap<>(),new RepayReq());
    }
}
