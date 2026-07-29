package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.service.fundcore.credit.IdentifyCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

public class FenqileUploadOcrInfoProcessTest extends BaseMockTest {

    @InjectMocks
    private FenqileUploadOcrInfoProcess process;

    @Mock
    private IdentifyCheckService service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testDoProcess() {
        List<JSONObject> verifyRes = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item","scan_ocr");
        jsonObject.put("is_verify",true);
        verifyRes.add(jsonObject);
        LendForm form = new LendForm();
        form.setBank("fenqilefund");
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder()
                        .identifyCheckResult(UserIdentifyCheckResult.builder()
                                .verifyRes(verifyRes)
                                .build())
                        .openId(anyString())
                        .build())
                .imagesFile(Maps.newHashMap())
                .lendForm(form)
                .build();

        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());
        process.doProcess(context,lendTransBo);

        when(service.uploadIdentifyInfo(lendTransBo)).thenReturn(null);
        process.doProcess(context,lendTransBo);

        when(service.uploadIdentifyInfo(lendTransBo)).thenReturn(FenqileUploadFileResult.builder().srcPaths(Maps.newHashMap()).status(StatusEnum.SUCCESS).build());
        process.doProcess(context,lendTransBo);

//        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_OCR_INFO, JSONObject.toJSONString(""), FenqileUploadFileResult.class)).thenReturn(null);
        process.doProcess(context,lendTransBo);

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.OPEN_ID,lendTransBo.getLendProcess().getOpenId());
        FenqileUploadFileResult result = FenqileUploadFileResult.builder().status(StatusEnum.FAIL).build();
        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_OCR_INFO, JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class)).thenReturn(result);
        process.doProcess(context,lendTransBo);

        FenqileUploadFileResult successResult = FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).build();
        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_OCR_INFO, JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class)).thenReturn(successResult);
        process.doProcess(context,lendTransBo);

        try {
            when(service.uploadIdentifyInfo(lendTransBo)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){

        }

        jsonObject.put("is_verify",false);
        verifyRes.add(jsonObject);
        LendTransBo lendTransBo2 = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder()
                        .identifyCheckResult(UserIdentifyCheckResult.builder()
                                .verifyRes(verifyRes)
                                .build())
                        .openId("openid")
                        .build())
                .imagesFile(Maps.newHashMap())
                .lendForm(form)
                .build();

        ProcessContext<LendTransBo> context2 = new MockDataBuilder.InnerProcessContext(new ProcessInfo());
        process.doProcess(context2,lendTransBo2);
    }

    @Test
    public void testGetName() {
    }
}