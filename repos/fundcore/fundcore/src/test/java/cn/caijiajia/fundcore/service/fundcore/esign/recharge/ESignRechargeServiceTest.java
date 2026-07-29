package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ESignRechargeServiceTest extends BaseMockTest {

    @InjectMocks
    ESignRechargeService service;
    @Mock
    private RedisClient redisClient;
    @Mock
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Mock
    private IFileTransferService fileTransferService;
    @Mock
    private ESignProducer eSignProducer;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private BfFlowService bfFlowService;
    @Mock
    private ContractSignLogService contractSignLogService;
    @Mock
    private ObtainCardService obtainCardService;

    @Test
    public void recharge() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("HAMIBANK");
        stageOrder.setUid("CH111");
        stageOrder.setBizSerial("SRCB111");
        stageOrder.setRespInfo("{}");
        when(stageOrderService.getStageOrderWithBLOBsByOrderNo(Mockito.anyString())).thenReturn(stageOrder);
        List<EsignConfig.BankEsignInfo> bankEsignInfos = new ArrayList<>();
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("srcb_temp");
        bankEsignInfos.add(bankEsignInfo);
        when(eSignConfigAnalysisService.getRechargeInfo(Mockito.anyString(), Mockito.anyString())).thenReturn(bankEsignInfos);
        Map<String, List<String>> firstOrderRechargeBankTemplate = new HashMap<>();
        firstOrderRechargeBankTemplate.put("HAMIBANK", new ArrayList<>());
        when(configs.getFirstOrderRechargeBankTemplate()).thenReturn(firstOrderRechargeBankTemplate);

        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setRsv3("1111");
        creditInfo.setCreditNo("CH111");
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);

        UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        when(obtainUserInfoService.getUserInfo((anyString()))).thenReturn(userApplyInfoResp);

        when(contractSignLogService.selectByStageOrderNoAndTemplateCode(anyString(), anyString())).thenReturn(null);
        doNothing().when(contractSignLogService).insertSelective(any());

        FileTransferResultBo resultBo = new FileTransferResultBo();
        resultBo.setStatus(StatusEnum.SUCCESS);
        resultBo.setDstPath("/file");
        when(fileTransferService.executeFileTransfer(any())).thenReturn(resultBo);
        service.recharge("CH11", "HAMIBANK", new Date());

    }


    @Test
    public void recharge2() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("YUECAI");
        stageOrder.setUid("CH111");
        stageOrder.setBizSerial("SRCB111");
        stageOrder.setRespInfo("{}");
        when(stageOrderService.getStageOrderWithBLOBsByOrderNo(Mockito.anyString())).thenReturn(stageOrder);
        List<EsignConfig.BankEsignInfo> bankEsignInfos = new ArrayList<>();
        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo();
        bankEsignInfo.setTemplateCode("srcb_temp");
        bankEsignInfos.add(bankEsignInfo);
        when(eSignConfigAnalysisService.getRechargeInfo(Mockito.anyString(), Mockito.anyString())).thenReturn(bankEsignInfos);
        Map<String, List<String>> firstOrderRechargeBankTemplate = new HashMap<>();
        firstOrderRechargeBankTemplate.put("YUECAI", new ArrayList<>());
        when(configs.getFirstOrderRechargeBankTemplate()).thenReturn(firstOrderRechargeBankTemplate);

        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setRsv3("1111");
        creditInfo.setCreditNo("CH111");
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);

        UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        when(obtainUserInfoService.getUserInfo((anyString()))).thenReturn(userApplyInfoResp);

        when(contractSignLogService.selectByStageOrderNoAndTemplateCode(anyString(), anyString())).thenReturn(null);
        doNothing().when(contractSignLogService).insertSelective(any());

        when(fileTransferService.executeFileTransfer(any())).thenReturn(null);

        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setCreditCardNo("CH11");
        lendTransBo.setLendForm(lendForm);
        CreditApplyResult creditApplyResult = new CreditApplyResult();
        creditApplyResult.setCreditNo("CH11");
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setCreditResult(creditApplyResult);
        lendTransBo.setLendProcess(lendProcessParam);
        JSONObject requestParam = new JSONObject();
        requestParam.put("value", JSON.toJSONString(lendTransBo));
        bfFlowInfo.setRequestParam(requestParam.toJSONString());

        when(bfFlowService.queryBfFlow(anyString(), any())).thenReturn(bfFlowInfo);

        CardVo cardVo = new CardVo();
        cardVo.setCardType(CardType.DEBIT);
        when(obtainCardService.getCardInfo(anyString())).thenReturn(cardVo);
        service.recharge("CH11", "YUECAI", new Date());

    }



}