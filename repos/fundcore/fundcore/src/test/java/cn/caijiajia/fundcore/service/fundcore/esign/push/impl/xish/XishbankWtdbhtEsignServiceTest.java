package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xish;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;

/**
 * @author 胡彪
 * @date 2020-07-14
 */
public class XishbankWtdbhtEsignServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankWtdbhtEsignService xishbankWtdbhtEsignService;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private ObtainCardService obtainCardService;
    @Mock
    private LoanClient loanOrdersInfoClient;

    @Test
    public void testSuccess() {
        Mockito.doReturn(UserApplyInfoResp.builder().build()).when(obtainUserInfoService).getUserInfo(Mockito.anyString());
        Mockito.doReturn(new CardVo()).when(obtainCardService).getCardInfo(Mockito.anyString());

        StageOrdersResp stageOrdersResp = StageOrdersResp.builder()
                .ordersInfoList(Lists.newArrayList(OrdersInfo.builder().lendStatus(StagePlanStatusEnum.LENDING.name()).build()))
                .build();
        Mockito.doReturn(stageOrdersResp).when(loanOrdersInfoClient).getLoanOrdersInfo(Mockito.anyMap());


        LendForm lendForm = LendForm.builder().totalStage(6).amount(100).debitCardNo("1").build();
        lendForm.setUid("1");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(lendForm)
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().build())
                .build();

        EsignConfig.BankEsignInfo info = new EsignConfig.BankEsignInfo();
        xishbankWtdbhtEsignService.param(info, lendTransBo, new HashMap<>());
    }

//    @Test
//    public void testException() {
//        StageOrdersResp stageOrdersResp = StageOrdersResp.builder()
//                .ordersInfoList(Lists.newArrayList(OrdersInfo.builder().lendStatus(StagePlanStatusEnum.PAY_OFF.name()).build()))
//                .build();
//        Mockito.doReturn(stageOrdersResp).when(loanOrdersInfoClient).getLoanOrdersInfo(Mockito.anyMap());
//
//        when(obtainUserInfoService.getUserInfo(any())).thenReturn(new UserApplyInfoResp());
//
//        when(resourceMappingTool.getWarrantyFeeNew(isNull(), isNull())).thenReturn(1);
//
//        LendForm lendForm = LendForm.builder().totalStage(6).amount(100).build();
//        lendForm.setUid("1");
//        LendTransBo lendTransBo = LendTransBo.builder()
//                .bizSupport(BizSupportEnum.CREDIT)
//                .lendForm(lendForm)
//                .bank("XISHBANK")
//                .lendProcess(LendProcessParam.builder().build())
//                .build();
//
//        EsignConfig.BankEsignInfo info = new EsignConfig.BankEsignInfo();
//
//        xishbankWtdbhtEsignService.param(info, lendTransBo, new HashMap<>());
//    }
}
