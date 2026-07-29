package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class PsbcxjCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    PsbcxjCollectionFileBuilderService service;
    @Mock
    private ObtainImageInfoService obtainImageInfoService;
    @Mock
    private ContractLogService contractLogService;

    @Test
    public void builder() {
        ImageInfoResp infoResp = new ImageInfoResp();
        infoResp.setBizDate(new Date());
        infoResp.setLivePhotos(Arrays.asList("11111"));
        infoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        when(obtainImageInfoService.getImageInfo(anyString())).thenReturn(infoResp);

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("ht_111");
        when(contractLogService.queryContractLogByOrderNo(any())).thenReturn(Arrays.asList(contractLog));

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");

        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        lendTransBo.setDataJson(new JSONObject());


        JSONObject extraParam = new JSONObject();
        extraParam.put("tencentFace", "1");
        service.builder(lendTransBo, extraParam);
    }

    @Test
    public void builder2() {
        ImageInfoResp infoResp = new ImageInfoResp();
        infoResp.setBizDate(new Date());
        infoResp.setLivePhotos(Arrays.asList("11111"));
        infoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        when(obtainImageInfoService.getImageInfo(anyString())).thenReturn(infoResp);

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("zyxj_grxfdkht");
        when(contractLogService.queryContractLogByOrderNo(any())).thenReturn(Arrays.asList(contractLog));

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");

        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        lendTransBo.setDataJson(new JSONObject());

        JSONObject extraParam = new JSONObject();
        extraParam.put("tencentFace", "1");
        service.builder(lendTransBo, extraParam);
    }

    @Test
    public void getFileName() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");

        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        lendTransBo.setDataJson(new JSONObject());

        JSONObject extraParam = new JSONObject();
        extraParam.put("tencentFace", "1");
        extraParam.put("fileName", "fileName");
        service.getFileName(lendTransBo, extraParam);

    }

    @Test
    public void getFileName2() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");

        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setRsv1("111");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("creditInfo", creditInfo);
        lendTransBo.setDataJson(jsonObject);

        JSONObject extraParam = new JSONObject();
        extraParam.put("tencentFace", "1");
        extraParam.put("fileName", "fileName");
        service.getFileName(lendTransBo, extraParam);

    }
}