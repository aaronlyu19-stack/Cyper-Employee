package cn.caijiajia.hbloandeal.service.card.impl;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.configs.HeavyPreLoanConfig;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentSendResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.service.SignPaymentService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.util.PreLoanConfigService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/2/16 11:12 AM
 */
public class CardServiceTest extends BaseMockTest {
    @InjectMocks
    private CardService cardService;

    @Mock
    private PreLoanConfigService preLoanConfigService;

    @Mock
    private Configs configs;

    @Mock
    private SignPaymentService signPaymentService;

    @Mock
    private ISignCardService signCardService;

    @Test
    public void getDictItemName() {
        VcodeSendReq vcodeSendReq = new VcodeSendReq();
        vcodeSendReq.setLendType(LendTypeEnum.PRELOAN.name());
        HeavyPreLoanConfig heavyPreLoanConfig = new HeavyPreLoanConfig();
        heavyPreLoanConfig.setPreLoanAllLoanMessage("jiahui");

        when(preLoanConfigService.getPreLoanConfig(Mockito.any())).thenReturn(heavyPreLoanConfig);
        when(configs.getPreLoanSignSwitch()).thenReturn(0);

        SignPaymentSendResp signPaymentSendResp = new SignPaymentSendResp();
        signPaymentSendResp.setSignStatus(false);
        signPaymentSendResp.setSeqNo("12");
        signPaymentSendResp.setMobile("12345");
        when(signPaymentService.send(Mockito.any())).thenReturn(signPaymentSendResp);
        cardService.signCardVCodeSend(vcodeSendReq);
    }

    @Test
    public void getDictItemNameV2() {
        VcodeSendReq vcodeSendReq = new VcodeSendReq();
        vcodeSendReq.setScene("SWITCH_DEBIT_CARD");
        vcodeSendReq.setBankInfoToken("sdfdf");
        HeavyPreLoanConfig heavyPreLoanConfig = new HeavyPreLoanConfig();
        heavyPreLoanConfig.setPreLoanAllLoanMessage("jiahui");

        when(preLoanConfigService.getPreLoanConfig(Mockito.any())).thenReturn(heavyPreLoanConfig);
        when(configs.getPreLoanSignSwitch()).thenReturn(0);

        SignPaymentSendResp signPaymentSendResp = new SignPaymentSendResp();
        signPaymentSendResp.setSignStatus(false);
        signPaymentSendResp.setSeqNo("12");
        signPaymentSendResp.setMobile("12345");
        when(signPaymentService.send(Mockito.any())).thenReturn(signPaymentSendResp);
        cardService.signCardVCodeSend(vcodeSendReq);
    }


    @Test
    public void getDictItemNameV3() {
        VcodeSendReq vcodeSendReq = new VcodeSendReq();
        vcodeSendReq.setBankInfoToken("sdfdf");
        vcodeSendReq.setBanks("shanghai");
        vcodeSendReq.setScene(VCodeSceneCode.MY_BILL.name());
        vcodeSendReq.setBusinessType(BizTypeCode.TT_CASH.name());
        vcodeSendReq.setRepayCardId("34dddfef-5d72-40b7-8ef6-4c91b995e90a");

        HeavyPreLoanConfig heavyPreLoanConfig = new HeavyPreLoanConfig();
        heavyPreLoanConfig.setPreLoanAllLoanMessage("jiahui");

        when(preLoanConfigService.getPreLoanConfig(Mockito.any())).thenReturn(heavyPreLoanConfig);
        when(configs.getPreLoanSignSwitch()).thenReturn(0);

        SignPaymentSendResp signPaymentSendResp = new SignPaymentSendResp();
        signPaymentSendResp.setSignStatus(false);
        signPaymentSendResp.setSeqNo("12");
        signPaymentSendResp.setMobile("12345");
        when(signPaymentService.send(Mockito.any())).thenReturn(signPaymentSendResp);

        VCodeSendOutput output = new VCodeSendOutput();
        output.setNeedVerifyCode(true);
        output.setTip("1");
        output.setSeqNo("2");
        output.setMobile("3");
        when(signCardService.signCardVCodeSend(Mockito.any())).thenReturn(output);
        cardService.signCardVCodeSend(vcodeSendReq);
    }

    public void signCardVCodeVerify() {

    }

}