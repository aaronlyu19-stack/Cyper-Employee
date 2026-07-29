package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import com.google.common.collect.Lists;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

import javax.inject.Inject;
import java.util.HashMap;

public class YillionRepayChannelCustomTest extends BaseMockTest {


    @InjectMocks
    private YillionRepayChannelCustom custom;
    @Mock
    private CommonRecordService commonRecordService;

    @Test
    public void testGetRepayChannel() {
        PreRepayReq preRepayReq = PreRepayReq.builder().stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("test").build())).build();
        StageOrder stageOrder = new StageOrder();
        when(commonRecordService.getStageOrder(anyString())).thenReturn(stageOrder);

        RepayChannelEnum result = custom.getRepayChannel(preRepayReq, new HashMap<>());
        Assert.assertEquals(result,RepayChannelEnum.YILLION);

        stageOrder.setLoanOrg("test");
        RepayChannelEnum result1 = custom.getRepayChannel(preRepayReq, new HashMap<>());
        Assert.assertEquals(result1,RepayChannelEnum.PAYMENT);
    }
}