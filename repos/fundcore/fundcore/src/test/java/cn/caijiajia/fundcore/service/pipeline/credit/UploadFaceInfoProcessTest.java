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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

public class UploadFaceInfoProcessTest extends BaseMockTest {

    @InjectMocks
    private UploadFaceInfoProcess process;
    @Mock
    private IdentifyCheckService service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testDoProcess() {
        List<JSONObject> verifyRes = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item","face_verify");
        jsonObject.put("is_verify",true);
        verifyRes.add(jsonObject);
        LendForm form = new LendForm();
        form.setBank("fenqilefund");
        HashMap<String, String> hashMap = Maps.newHashMap();
        hashMap.put("livePhoto1","/test/live/");
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder()
                        .identifyCheckResult(UserIdentifyCheckResult.builder()
                                .verifyRes(verifyRes)
                                .build())
                        .openId(anyString())
                        .build())
                .dataJson(new JSONObject())
                .imagesFile(hashMap)
                .lendForm(form)
                .build();

        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());

        when(service.faceVeriry(lendTransBo)).thenReturn(null);
        process.doProcess(context,lendTransBo);

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.OPEN_ID,lendTransBo.getLendProcess().getOpenId());
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put("image_best", lendTransBo.getImagesFile().get("livePhoto1"));
        FenqileUploadFileResult processResult = FenqileUploadFileResult.builder().status(StatusEnum.PROCESS).build();
        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_DATA,
                JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class)).thenReturn(processResult);
        process.doProcess(context,lendTransBo);

        FenqileUploadFileResult failResult = FenqileUploadFileResult.builder().status(StatusEnum.FAIL).build();
        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_DATA,
                JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class)).thenReturn(failResult);
        process.doProcess(context,lendTransBo);

        FenqileUploadFileResult successResult = FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).build();
        when(fundGatewayAdaptor.sendMsg(form.getBank(), TransCodeEnum.UPLOAD_DATA,
                JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class)).thenReturn(successResult);
        process.doProcess(context,lendTransBo);

        hashMap = new HashMap<>();
        lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder()
                        .identifyCheckResult(UserIdentifyCheckResult.builder()
                                .verifyRes(verifyRes)
                                .build())
                        .openId(anyString())
                        .build())
                .dataJson(new JSONObject())
                .imagesFile(hashMap)
                .lendForm(form)
                .build();
        when(service.faceVeriry(lendTransBo)).thenReturn(null);
        process.doProcess(context,lendTransBo);

        Map map = new HashMap();
        FenqileUploadFileResult successRes = FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).srcPaths(map).build();
        when(service.faceVeriry(lendTransBo)).thenReturn(successRes);
        process.doProcess(context,lendTransBo);

        jsonObject.put("is_verify",false);
        lendTransBo.setDataJson(jsonObject);
        process.doProcess(context,lendTransBo);

        try {
            when(service.faceVeriry(lendTransBo)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){}
    }
}