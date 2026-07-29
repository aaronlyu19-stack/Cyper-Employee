package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class IdentifyCheckProcessTest extends BaseMockTest {

    @InjectMocks
    private IdentifyCheckProcess process;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testDoProcess() {
        LendForm lendForm = new LendForm();
        lendForm.setUid("uid");
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).lendProcess(LendProcessParam.builder().openId("openid").build()).build();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.OPEN_ID,"openid");
        dataJson.put(GwParamKeyConstant.UID,"uid");
        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());

        UserIdentifyCheckResult result = UserIdentifyCheckResult.builder().status(StatusEnum.SUCCESS).checkIdentity(Boolean.FALSE).build();
        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class)).thenReturn(result);
        process.doProcess(context,lendTransBo);
        Mockito.verify(fundGatewayAdaptor,times(1)).sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class);

        UserIdentifyCheckResult failResult = UserIdentifyCheckResult.builder().status(StatusEnum.FAIL).checkIdentity(Boolean.FALSE).build();
        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class)).thenReturn(failResult);
        process.doProcess(context,lendTransBo);
        Mockito.verify(fundGatewayAdaptor,times(2)).sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class);

        try {
            when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                    JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){}

    }
}