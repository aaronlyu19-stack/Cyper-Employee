package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.util.DateUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AibankESignRechargeServiceTest extends BaseMockTest {

    @InjectMocks
    AibankESignRechargeService service;
    @Mock
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Mock
    private IFileTransferService fileTransferService;
    @Mock
    private ESignProducer eSignProducer;
    @Mock
    private S3Service s3Service;
    @Mock
    private ContractSignLogService contractSignLogService;

    @Test
    public void recharge() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("SRCBANK");
        stageOrder.setUid("111111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("concat");
        when(eSignConfigAnalysisService.getRechargeInfo(anyString(),anyString())).thenReturn(Arrays.asList(bankEsignInfo));
        when(contractSignLogService.selectByStageOrderNoAndTemplateCode(any(), anyString())).thenReturn(null);
        Map<String, List<String>> firstOrderRechargeBankTemplate = new HashMap<>();
        firstOrderRechargeBankTemplate.put("SRCBANK", Arrays.asList("concat"));
        when(configs.getFirstOrderRechargeBankTemplate()).thenReturn(firstOrderRechargeBankTemplate);
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setRsv1("11");
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);
        when(s3Service.doesObjectExist(isNull(), anyString())).thenReturn(true);
        service.recharge("CH111", "SRCBANK", new Date());
    }

    @Test
    public void recharge2() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("SRCBANK");
        stageOrder.setUid("111111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("concat");
        when(eSignConfigAnalysisService.getRechargeInfo(anyString(),anyString())).thenReturn(Arrays.asList(bankEsignInfo));
        when(contractSignLogService.selectByStageOrderNoAndTemplateCode(any(), anyString())).thenReturn(null);
        doNothing().when(contractSignLogService).insertSelective(any());
        Map<String, List<String>> firstOrderRechargeBankTemplate = new HashMap<>();
        firstOrderRechargeBankTemplate.put("SRCBANK", Arrays.asList("concat1"));
        when(configs.getFirstOrderRechargeBankTemplate()).thenReturn(firstOrderRechargeBankTemplate);
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setRsv1("11");
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);
        when(creditInfoService.queryCreditInfoWithBLOBs(any())).thenReturn(creditInfo);
        when(s3Service.doesObjectExist(isNull(), anyString())).thenReturn(false);
        when(fileTransferService.executeFileTransfer(any())).thenReturn(null);
        service.recharge("CH111", "SRCBANK", DateUtils.addDay(new Date(), -1));
    }
}