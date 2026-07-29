package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.client.LoanCoreClient;
import cn.caijiajia.repayfront.client.delegate.TradeOrderFeignDelegator;
import cn.caijiajia.repayfront.common.req.RepayOrderModeGrayReq;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.service.IGrayCheckModeService;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiRepayGrayCheckServiceImpl;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiSettleGrayCheckServiceImpl;
import cn.caijiajia.repayfront.service.impl.graycheckmode.SingleRepayGrayCheckServiceImpl;
import cn.caijiajia.repayfront.util.FiledUtil;
import cn.caijiajia.repayfront.util.ResourceUtil;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/01/17 17:47
 */
@RunWith(MockitoJUnitRunner.class)
public class RepayGrayServiceImplTest {

    @InjectMocks
    private RepayOrderServiceImpl repayOrderService;
    @Mock
    private LoanCoreClient loanCoreClient;
    @Mock
    private ConfigsFunction configsFunction;
    @Mock
    private IFundConfigGather fundConfigGather;
    @Mock
    private Map<String, IGrayCheckModeService> grayCheckModeServiceMap;
    @Mock
    private ThreadPoolTaskExecutor grayCheckTaskExecutor;
    @Mock
    private ModelMapper modelMapper;
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private MultiRepayGrayCheckServiceImpl multiRepayGrayCheckService;
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private MultiSettleGrayCheckServiceImpl multiSettleGrayCheckService;
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private SingleRepayGrayCheckServiceImpl singleRepayGrayCheckService;
    @Mock
    private TradeOrderFeignDelegator tradeOrderFeignDelegator;
    @Mock
    private Configs configs;

    @Test
    public void test3() throws IOException {
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/单期还款-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        Mockito.when(tradeOrderFeignDelegator.queryStagePlan(Mockito.any())).thenReturn(stagePlanDoms);
        this.repayGrayModeCheck(repayOrderModeGrayReq);
    }

    @Test
    public void test4() throws IOException {
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/多期还款-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        Mockito.when(tradeOrderFeignDelegator.queryStagePlan(Mockito.any())).thenReturn(stagePlanDoms);
        this.repayGrayModeCheck(repayOrderModeGrayReq);
    }

    @Test
    public void test5() throws IOException {
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/多期结清-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        Mockito.when(tradeOrderFeignDelegator.queryStagePlan(Mockito.any())).thenReturn(stagePlanDoms);
        this.repayGrayModeCheck(repayOrderModeGrayReq);
    }

    private void repayGrayModeCheck(RepayOrderModeGrayReq repayOrderModeGrayReq) {
        Mockito.when(grayCheckModeServiceMap.get("MULTI_SETTLE")).thenReturn(multiSettleGrayCheckService);
        Mockito.when(grayCheckModeServiceMap.get("MULTI_REPAY")).thenReturn(multiRepayGrayCheckService);
        Mockito.when(grayCheckModeServiceMap.get("SINGLE_REPAY")).thenReturn(singleRepayGrayCheckService);
        FiledUtil.setSuperField("modelMapper", singleRepayGrayCheckService, new ModelMapper());
        FiledUtil.setSuperField("modelMapper", multiRepayGrayCheckService, new ModelMapper());
        Mockito.when(configs.getGrayCheckModeConfig()).thenReturn(new GrayCheckModeConfig());
        Mockito.when(configs.getNoCheckUidList()).thenReturn(Lists.newArrayList(repayOrderModeGrayReq.getUid()));
        FiledUtil.setField("configs", singleRepayGrayCheckService, configs);
        FiledUtil.setField("configs", multiRepayGrayCheckService, configs);
        FiledUtil.setField("configs", multiSettleGrayCheckService, configs);
        FiledUtil.setField("modelMapper", repayOrderService, new ModelMapper());
        repayOrderService.repayGrayModeCheck(repayOrderModeGrayReq);
    }
}
