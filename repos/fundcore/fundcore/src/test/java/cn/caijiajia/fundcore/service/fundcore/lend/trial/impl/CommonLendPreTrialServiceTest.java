package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class CommonLendPreTrialServiceTest extends BaseMockTest {

    @InjectMocks
    private CommonLendPreTrialService service;

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Mock
    private ObtainUserInfoService obtainUserInfoService;

    @Mock
    private IObtainDataService obtainDataService;

    @Mock
    private CreditInfoService creditInfoService;

    @Mock
    private SequenceUtil sequenceUtil;

    @Mock
    private Configs configs;

    @Before
    public void setUpDeps() {
        Mockito.when(sequenceUtil.getSeqNo(ArgumentMatchers.anyString(), ArgumentMatchers.any(BizSupportEnum.class)))
                .thenReturn("REQ_001");
        UserApplyInfoResp userInfo = new UserApplyInfoResp();
        userInfo.setIdentificationNo("110101199001011234");
        Mockito.when(obtainUserInfoService.getUserInfo(ArgumentMatchers.anyString())).thenReturn(userInfo);
        Mockito.when(obtainDataService.obtainDate(ArgumentMatchers.anyString(),
                        ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(new JSONObject());
        Mockito.when(creditInfoService.queryCreditInfo(ArgumentMatchers.any())).thenReturn(new CreditInfo());
        Mockito.when(configs.getChannel()).thenReturn(Collections.singletonMap("YIZHIFU", "BD"));
    }

    private LendTransBo buildBo() {
        LendForm form = LendForm.builder().build();
        form.setUid("uid_001");
        form.setBank("YIZHIFU");
        form.setAmount(100000);
        form.setTotalStage(12);
        form.setStageOrderNo("SO_001");
        form.setAssetId("ASSET_YZF");
        form.setBizType("LEND");
        return LendTransBo.builder()
                .bank("YIZHIFU")
                .lendForm(form)
                .lendProcess(LendProcessParam.builder().build())
                .build();
    }

    @Test
    public void refreshLoanTrialNo_成功路径_返回网关_loanTrialNo() {
        LendTrialResult resp = new LendTrialResult();
        resp.setStatus(StatusEnum.SUCCESS);
        resp.setLoanTrialNo("LTN_NEW_001");
        Mockito.when(fundGatewayAdaptor.sendMsg(
                ArgumentMatchers.eq("YIZHIFU"),
                ArgumentMatchers.eq(TransCodeEnum.LEND_TRIAL),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.eq(LendTrialResult.class)))
                .thenReturn(resp);

        String result = service.refreshLoanTrialNo(buildBo());

        assertEquals("LTN_NEW_001", result);
    }

    @Test(expected = RuntimeException.class)
    public void refreshLoanTrialNo_网关返回_null_抛_RuntimeException() {
        Mockito.when(fundGatewayAdaptor.sendMsg(
                ArgumentMatchers.anyString(),
                ArgumentMatchers.any(TransCodeEnum.class),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.eq(LendTrialResult.class)))
                .thenReturn(null);

        service.refreshLoanTrialNo(buildBo());
    }

    @Test(expected = RuntimeException.class)
    public void refreshLoanTrialNo_网关返回业务失败状态_抛_RuntimeException() {
        LendTrialResult resp = new LendTrialResult();
        resp.setStatus(StatusEnum.FAILED);
        resp.setRetCode("E001");
        resp.setRetMsg("amount invalid");
        Mockito.when(fundGatewayAdaptor.sendMsg(
                ArgumentMatchers.anyString(),
                ArgumentMatchers.any(TransCodeEnum.class),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.eq(LendTrialResult.class)))
                .thenReturn(resp);

        service.refreshLoanTrialNo(buildBo());
    }

    @Test(expected = RuntimeException.class)
    public void refreshLoanTrialNo_网关返回成功但_loanTrialNo_空_抛_RuntimeException() {
        LendTrialResult resp = new LendTrialResult();
        resp.setStatus(StatusEnum.SUCCESS);
        resp.setLoanTrialNo(null);
        Mockito.when(fundGatewayAdaptor.sendMsg(
                ArgumentMatchers.anyString(),
                ArgumentMatchers.any(TransCodeEnum.class),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.eq(LendTrialResult.class)))
                .thenReturn(resp);

        service.refreshLoanTrialNo(buildBo());
    }
}
