package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.upload.UploadFileProcess;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

public class IdentifyCheckServiceTest extends BaseMockTest {
    @InjectMocks
    private IdentifyCheckService service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private UploadDataService uploadDataService;

    @Test
    public void testAddEmergencyContact() {
        LendForm lendForm = new LendForm();
        lendForm.setUid("uid");
        LendTransBo lendTransBo = LendTransBo.builder().lendProcess(LendProcessParam.builder().openId("openid").build())
                .lendForm(lendForm).build();

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID,lendForm.getUid());
        dataJson.put(GwParamKeyConstant.OPEN_ID,lendTransBo.getLendProcess().getOpenId());
        dataJson.put(GwParamKeyConstant.DATA,lendTransBo.getDataJson());
        dataJson.put("lineal_kin_type",1);
        dataJson.put("friend_type",2);

        UserIdentifyCheckResult result = UserIdentifyCheckResult.builder().build();
        when(fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.ADD_EMERGENCY_CONTACT,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class)).thenReturn(result);
        UserIdentifyCheckResult result1 = service.addEmergencyContact(lendTransBo);
        Assert.assertEquals(result,result1);
    }

    @Test
    public void testUploadIdentifyInfo() {
        LendForm lendForm = new LendForm();
        lendForm.setBank("bank");
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder().idCard("idcard").custName("custname").build())
                .lendForm(lendForm).build();

        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();

        FenqileUploadFileResult result = FenqileUploadFileResult.builder().status(StatusEnum.FAIL).build();
        when(uploadDataService.uploadDataForFenqile(lendForm,uploadFaceImageInfoBo,UploadFileProcess.OCR)).thenReturn(result);
        service.uploadIdentifyInfo(lendTransBo);
        Assert.assertEquals(StatusEnum.FAIL,result.getStatus());
    }

    @Test
    public void testFaceVeriry() {
        LendForm lendForm = new LendForm();
        lendForm.setBank("bank");
        LendTransBo lendTransBo = LendTransBo.builder().lendProcess(LendProcessParam.builder().idCard("111").custName("111").build())
                .lendForm(lendForm).build();

        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();

        FenqileUploadFileResult result = FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).build();
        when(uploadDataService.uploadDataForFenqile(lendForm,uploadFaceImageInfoBo, UploadFileProcess.FACEING)).thenReturn(result);
        service.uploadIdentifyInfo(lendTransBo);
        Assert.assertEquals(StatusEnum.SUCCESS,result.getStatus());
    }
}