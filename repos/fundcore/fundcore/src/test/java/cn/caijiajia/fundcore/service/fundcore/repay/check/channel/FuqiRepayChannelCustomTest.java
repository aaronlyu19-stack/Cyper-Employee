package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import junit.framework.TestCase;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.service.fundcore.repay.pre.impl.CommonPreRepayService.CLAIM_MARK;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class FuqiRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private FuqiRepayChannelCustom custom;
    @Mock
    private CommonRecordService commonRecordService;

    @Test
    public void testGetRepayChannel() {
        PreRepayReq repayReq = PreRepayReq.builder().build();
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        RepayReq.StagePlanBo bo = RepayReq.StagePlanBo.builder().stageOrderNo("test").build();
        stagePlans.add(bo);

        repayReq.setStagePlans(stagePlans);
        Map<String, Integer> resultMap = Maps.newHashMap();

        StageOrder order = new StageOrder();
        when(commonRecordService.getStageOrder(anyString())).thenReturn(order);
        RepayChannelEnum repayChannel = custom.getRepayChannel(repayReq, resultMap);
        Assert.assertEquals(repayChannel,RepayChannelEnum.FUQILIANLIAN);

        order.setLoanOrg(CLAIM_MARK);
        RepayChannelEnum result = custom.getRepayChannel(repayReq,resultMap);
        Assert.assertEquals(result,RepayChannelEnum.PAYMENT);
    }

    @Test
    public void testGetBank() {
        BankEnum bank = custom.getBank();
        Assert.assertEquals(bank,BankEnum.FUQICBHB);
    }
}