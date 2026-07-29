package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class HamibankCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    private HamibankCollectionFileBuilderService hamibankCollectionFileBuilderService;
    @Mock
    private ContractLogService contractLogService;
    @Mock
    private ESignConfigs eSignConfigs;
    
    @Test
    public void builder() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("tencentFace", "1");
        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        JSONObject extraParam = new JSONObject();
        lendTransBo.setBizSupport(BizSupportEnum.LEND);

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfo(any())).thenReturn(creditInfo);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("ht_111");
        when(contractLogService.queryContractLogs(anyString(), any())).thenReturn(Arrays.asList(contractLog));

        Map<String, EsignConfig.BankEsignMapping> eSignMappings = new HashMap<>();
        EsignConfig.BankEsignMapping bankEsignMapping = new EsignConfig.BankEsignMapping();
        bankEsignMapping.setInterfaceId(Arrays.asList("fuqi.LEND"));
        eSignMappings.put("fuqi.LEND", bankEsignMapping);
        when(eSignConfigs.getESignMappings()).thenReturn(eSignMappings);

        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("ht_111");
        bankEsignInfo.setExactData("2022-01-01");
        eSignInfos.put("fuqi.LEND", bankEsignInfo);
        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);

        hamibankCollectionFileBuilderService.builder(lendTransBo,extraParam);
    }

    @Test
    public void builder2() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("Ch11000");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setApplyNo("1111");
        lendTransBo.setLendProcess(lendProcessParam);
        lendTransBo.setBank("fuqi");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("tencentFace", "1");
        Map<String, String> imagesFile = new HashMap<>();
        imagesFile.put("tencentFace", "1");
        lendTransBo.setImagesFile(imagesFile);
        lendTransBo.setBizSupport(BizSupportEnum.UPLOAD_IMAGES_FILE);

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfo(any())).thenReturn(creditInfo);

        hamibankCollectionFileBuilderService.builder(lendTransBo,jsonObject);
    }
}