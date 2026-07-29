package cn.caijiajia.repayfront.cases;

import cn.caijiajia.repayfront.ApplicationLoader;
import cn.caijiajia.repayfront.client.LoanSafetyRpc;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.configuration.impl.FundConfigGatherImpl;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckInput;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import cn.caijiajia.repayfront.mock.ConfigsMock;
import cn.caijiajia.repayfront.mock.FundConfigMock;
import cn.caijiajia.repayfront.mock.LoanRpcMock;
import cn.caijiajia.repayfront.service.impl.RepayToolServiceImpl;
import com.google.common.collect.Lists;
import org.junit.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Optional;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/23 15:20
 **/
@SpringBootTest(classes = RepayToolServiceTest.class)
@RunWith(SpringRunner.class)
@SpringBootApplication
@ActiveProfiles("local")
@ComponentScan({"cn.caijiajia", "cn.sunline"})
@ContextConfiguration(loader = ApplicationLoader.class)
@ConfigurationProperties(value = "application-local.properties")
@Ignore
public class RepayToolServiceTest {
    @Autowired
    public RepayToolServiceImpl repayToolService;
    @MockBean
    public Configs configs;
    @MockBean
    public LoanSafetyRpc loanSafetyRpc;
    @MockBean
    public FundConfigGatherImpl fundConfigGather;


    @Before
    public void setUp() throws Exception {
        ConfigsMock.stab(configs);
        FundConfigMock.stab(fundConfigGather);
        LoanRpcMock.stab(loanSafetyRpc);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void repayToolCheck() {
        List<RepayToolCheckStageOrderInfo> repayToolCheckStageOrderInfoList = Lists.newArrayList();
        RepayToolCheckStageOrderInfo repayToolCheckStageOrderInfo = RepayToolCheckStageOrderInfo.builder()
                .orderNo("BT202107131000068")
                .assetBank("XZTRUST")
                .assetId("XZTRUST_1")
                .build();
        repayToolCheckStageOrderInfoList.add(repayToolCheckStageOrderInfo);
        RepayToolCheckInput repayToolCheckInput = RepayToolCheckInput.builder()
                .uid("5ef72e95-29bc-46a2-908c-7ff620617693")
                .stageOrderInfoList(repayToolCheckStageOrderInfoList)
                .build();
        List<RepayToolCheckWrapper> repayToolCheckWrapperList = repayToolService.repayToolCheck(repayToolCheckInput);
        Assert.assertFalse("支付方式验证失败", repayToolCheckWrapperList.isEmpty());
    }

    @Test
    public void repayToolCheck4AliPay() {
        List<RepayToolCheckStageOrderInfo> repayToolCheckStageOrderInfoList = Lists.newArrayList();
        RepayToolCheckStageOrderInfo repayToolCheckStageOrderInfo = RepayToolCheckStageOrderInfo.builder()
                .orderNo("FP202205111000042")
                .assetBank("FOCUS_LOAN")
                .assetId("FOCUS_LOAN")
                .build();
        repayToolCheckStageOrderInfoList.add(repayToolCheckStageOrderInfo);
        RepayToolCheckInput repayToolCheckInput = RepayToolCheckInput.builder()
                .uid("0ebc5192-a164-4cde-bac9-65cbb8a53488")
                .stageOrderInfoList(repayToolCheckStageOrderInfoList)
                .build();
        List<RepayToolCheckWrapper> repayToolCheckWrapperList = repayToolService.repayToolCheck(repayToolCheckInput);
        Assert.assertFalse("支付方式验证失败", repayToolCheckWrapperList.isEmpty());
    }


    @Test
    public void weChatPay() {
        Optional<PayToolFundConfig> payToolFundConfigOptional = fundConfigGather.weChatPay("XZTRUST", "XZTRUST_1",false);
        Assert.assertNotNull(" fundConfigGather.weChatPay() return null", payToolFundConfigOptional);
    }

    @Test
    public void aliPaySdk() {
        Optional<PayToolFundConfig> payToolFundConfigOptional = fundConfigGather.aliPaySdk("XZTRUST", "XZTRUST_1", false);
        Assert.assertNotNull(" fundConfigGather.aliPaySdk() return null", payToolFundConfigOptional);
    }

    @Test
    public void aliPayApi() {
        Optional<PayToolFundConfig> payToolFundConfigOptional = fundConfigGather.aliPayApi("XZTRUST", "XZTRUST_1", false);
        Assert.assertNotNull(" fundConfigGather.aliPayApi() return null", payToolFundConfigOptional);
    }
}