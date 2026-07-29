package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xish;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;

/**
 * @author 胡彪
 * @date 2020-07-14
 */
public class XishbankZxjxxsqsEsignServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankZxjxxsqsEsignService xishbankZxjxxsqsEsignService;

    @Mock
    private ObtainUserInfoService obtainUserInfoService;

    @Test
    public void test() {

        Mockito.doReturn(UserApplyInfoResp.builder().build()).when(obtainUserInfoService).getUserInfo(Mockito.anyString());
        LendForm lendForm = LendForm.builder().totalStage(6).amount(100).build();
        lendForm.setUid("1");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(lendForm)
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().build())
                .build();

        EsignConfig.BankEsignInfo info = new EsignConfig.BankEsignInfo();
        xishbankZxjxxsqsEsignService.param(info, lendTransBo, new HashMap<>());
        Mockito.verify(obtainUserInfoService, Mockito.times(1)).getUserInfo(Mockito.anyString());
    }
}
