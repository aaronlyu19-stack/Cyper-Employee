package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.client.LoanCoreClient;
import cn.caijiajia.repayfront.client.delegate.TradeOrderFeignDelegator;
import cn.caijiajia.repayfront.common.req.RepayBillCheckReq;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.LoanTermBo;
import cn.caijiajia.repayfront.service.IGrayCheckModeService;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiRepayGrayCheckServiceImpl;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiSettleGrayCheckServiceImpl;
import cn.caijiajia.repayfront.service.impl.graycheckmode.SingleRepayGrayCheckServiceImpl;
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

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/01/17 17:47
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayOrderServiceImplTest {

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
    public void jTest(){
        //入参
        RepayBillCheckReq repayBillCheckReq = RepayBillCheckReq.builder()
                .uid("22221231")
                .billNoList(Lists.newArrayList("202402"))
                .repayWay(RepayWay.MANUAL_REPAY)
                .build();


        //订单有数据，资金配置无数据场景
        Mockito.when(loanCoreClient.getStageOrderByStmtNos(Mockito.any(),Mockito.anyList())).thenReturn(Lists.newArrayList(LoanTermBo.builder()
                .assetBank("AIBANKDCP")
                .assetId("AIBANKDCP_ZSPH")
                .lendStatus("LENDING")
                .build()));
        Mockito.when(fundConfigGather.getRepayControlModule(Mockito.any(),Mockito.any())).thenReturn(null);
        repayOrderService.repayBillCheck(repayBillCheckReq);

        //订单有数据，资金配置有数据场景
        Mockito.when(fundConfigGather.getRepayControlModule(Mockito.any(),Mockito.any())).thenReturn(new RepayControlModule());
        repayOrderService.repayBillCheck(repayBillCheckReq);


        Mockito.when(configs.getNoCheckUidList()).thenReturn(Lists.newArrayList("1111111"));
        repayOrderService.repayCheck(RepaymentCheckReq.builder().repayOrderVoList(Lists.newArrayList(RepayOrderVo.builder().uid("1111111").build())).build());
    }

    @Test
    public void test2() {
        //订单还款中
        RepayBillCheckReq repayBillCheckReq = RepayBillCheckReq.builder()
                .uid("22221231")
                .billNoList(Lists.newArrayList("202402"))
                .repayWay(RepayWay.MANUAL_REPAY)
                .build();
        Mockito.when(loanCoreClient.getStageOrderByStmtNos(Mockito.any(),Mockito.anyList())).thenReturn(Lists.newArrayList(LoanTermBo.builder()
                .assetBank("AIBANKDCP")
                .assetId("AIBANKDCP_ZSPH")
                .lendStatus("LENDING")
                .payFlag("Y")
                .build()));
        Mockito.when(fundConfigGather.getRepayControlModule(Mockito.any(),Mockito.any())).thenReturn(new RepayControlModule());
        repayOrderService.repayBillCheck(repayBillCheckReq);
    }
}
