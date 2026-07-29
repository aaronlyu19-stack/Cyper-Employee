package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class GetOpenIdProcessTest extends BaseMockTest {

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private CreditInfoService creditInfoService;
    @Mock
    private CreditInfoMapper creditInfoMapper;

    @InjectMocks
    private GetOpenIdProcess process;

    @Test
    public void testDoProcess() {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("fenqilefund");
        lendForm.setUid("uid");
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).code("code")
                .lendProcess(LendProcessParam.builder().build()).build();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "code");

        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(null);
        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());
        process.doProcess(context,lendTransBo);
        Mockito.verify(fundGatewayAdaptor,times(1)).sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class);

        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class))
                .thenReturn(UserRegisterResult.builder().status(StatusEnum.SUCCESS).openId("openid").build());
        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setBankAccountNo("openid");
        when(creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition())).thenReturn(creditInfo);
        process.doProcess(context,lendTransBo);
        Mockito.verify(fundGatewayAdaptor,times(2)).sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class);

        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class))
                .thenReturn(UserRegisterResult.builder().status(StatusEnum.FAIL).openId("openid").build());
        process.doProcess(context,lendTransBo);
        Mockito.verify(fundGatewayAdaptor,times(3)).sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class);

        JSONObject dataJson = new JSONObject();
        dataJson.put("code", "code");
        try {
            when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                    JSONObject.toJSONString(dataJson), UserRegisterResult.class)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){

        }
        Mockito.verify(fundGatewayAdaptor,times(4)).sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class);

    }
}