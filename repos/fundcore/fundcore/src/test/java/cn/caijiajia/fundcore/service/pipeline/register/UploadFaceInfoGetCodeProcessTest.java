package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.upload.UploadFileProcess;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;

import static org.mockito.Mockito.when;

public class UploadFaceInfoGetCodeProcessTest extends BaseMockTest {

    @InjectMocks
    private UploadFaceInfoGetCodeProcess process;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testDoProcess() {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("fenqilefund");
        lendForm.setUid("uid");
        HashMap<String, String> map = new HashMap<>();
        map.put(UploadFileProcess.FACEING,"/test/jpg/");
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).imagesFile(map).lendProcess(new LendProcessParam()).build();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        jsonObject.put(GwParamKeyConstant.UID,lendForm.getUid());
        jsonObject.put("image_best",lendTransBo.getImagesFile().get(UploadFileProcess.FACEING));
        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());

        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(null);
        process.doProcess(context,lendTransBo);

        UserRegisterResult processRes = UserRegisterResult.builder().status(StatusEnum.PROCESS).code("code").build();
        when(fundGatewayAdaptor.sendMsg("fenqilefund", TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(processRes);
        process.doProcess(context,lendTransBo);

        UserRegisterResult successRes = UserRegisterResult.builder().status(StatusEnum.SUCCESS).build();
        when(fundGatewayAdaptor.sendMsg("fenqilefund", TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(successRes);
        process.doProcess(context,lendTransBo);

        successRes = UserRegisterResult.builder().status(StatusEnum.SUCCESS).code("code").build();
        when(fundGatewayAdaptor.sendMsg("fenqilefund", TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(successRes);
        process.doProcess(context,lendTransBo);

        UserRegisterResult failRes = UserRegisterResult.builder().status(StatusEnum.FAIL).build();
        when(fundGatewayAdaptor.sendMsg("fenqilefund", TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(jsonObject), UserRegisterResult.class)).thenReturn(failRes);
        process.doProcess(context,lendTransBo);
    }
}