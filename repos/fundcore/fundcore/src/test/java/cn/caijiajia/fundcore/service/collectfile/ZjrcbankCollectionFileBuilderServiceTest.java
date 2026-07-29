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
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ZjrcbankCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    ZjrcbankCollectionFileBuilderService service;
    @Mock
    private ContractLogService contractLogService;
    @Mock
    private ESignConfigs eSignConfigs;


    @Test
    public void builder() {

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("ht_111");
        when(contractLogService.queryContractLog(anyString(), anyString())).thenReturn(contractLog);

        Map<String, EsignConfig.BankEsignMapping> eSignMappings = new HashMap<>();
        EsignConfig.BankEsignMapping bankEsignMapping = new EsignConfig.BankEsignMapping();
        bankEsignMapping.setInterfaceId(Arrays.asList("fuqi"));
        eSignMappings.put("fuqi", bankEsignMapping);
        eSignMappings.put("fuqi.CREDIT", bankEsignMapping);
        when(eSignConfigs.getESignMappings()).thenReturn(eSignMappings);
        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("ht_111");
        bankEsignInfo.setExactData("2022-01-01");
        eSignInfos.put("fuqi", bankEsignInfo);
        eSignInfos.put("fuqi.CREDIT", bankEsignInfo);

        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);


        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH11111");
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
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        service.builder(lendTransBo, jsonObject);
    }


    @Test
    public void builder2() {

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("ht_111");
        when(contractLogService.queryContractLog(anyString(), anyString())).thenReturn(contractLog);

        Map<String, EsignConfig.BankEsignMapping> eSignMappings = new HashMap<>();
        EsignConfig.BankEsignMapping bankEsignMapping = new EsignConfig.BankEsignMapping();
        bankEsignMapping.setInterfaceId(Arrays.asList("fuqi"));
        eSignMappings.put("fuqi", bankEsignMapping);
        eSignMappings.put("fuqi.LEND", bankEsignMapping);
        when(eSignConfigs.getESignMappings()).thenReturn(eSignMappings);
        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("ht_111");
        bankEsignInfo.setExactData("2022-01-01");
        eSignInfos.put("fuqi", bankEsignInfo);
        eSignInfos.put("fuqi.LEND", bankEsignInfo);

        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH11111");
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
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        service.builder(lendTransBo, jsonObject);
    }

}