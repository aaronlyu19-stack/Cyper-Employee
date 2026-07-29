package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.RepayTrialServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.payment.RepayByPaymentService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.junit.Assert.*;

public class CommonRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private CommonRepayService service;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private RepayLogService repayLogService;
    @Mock
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private PaymentAdapter paymentAdapter;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private BankInfoConfigs bankInfoConfigs;
    @Mock
    private RepayTrialServiceFactory repayTrialServiceFactory;
    @Mock
    private RepayByPaymentService repayByPaymentService;
    @Mock
    private YillionRepayNotifyService yillionRepayNotifyService;
    @Mock
    private ValidationLogService validationLogService;
    @Mock
    private IObtainDataService obtainDataService;

    @Test
    public void repay() {
    }

    @Test
    public void repayApply() {
    }

    @Test
    public void repaySync() {
    }

    @Test
    public void repayNotify() {
    }

    @Test
    public void repayQuery() {
    }

    @Test
    public void getPaymentQuery() {
    }

    @Test
    public void createRepayTransLog() {
    }

    @Test
    public void prepareRepayParam() {
    }

    @Test
    public void confirmRepayDeduction() {
    }

    @Test
    public void obtainDataByStrategy() {
    }

    @Test
    public void repayConfirm() {
    }
}