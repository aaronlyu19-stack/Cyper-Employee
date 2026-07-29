package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertV2Info;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.PRE_LEND_RECORD_ALL;
import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.TRY_LEND_RECORD_ALL;
import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.RISK_BLOCK_DEFAULT;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class LendBlockServiceTest extends BaseMockTest {

    @InjectMocks
    private LendBlockService lendBlockService;

    @Mock
    private Configs configs;

    @Mock
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private ForceBlockSupportService forceBlockSupportService;

    @Mock
    private SupplementLoanService supplementLoanService;

    @Mock
    private RiskBlockDealService riskBlockDealService;

    @Mock
    private RiskBlockSupportService riskBlockSupportService;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Mock
    private SwitchConfigService switchConfigService;

    @Mock
    private TnqBillClientV2 tnqBillClientV2;


    @Test
    public void dealForceBlockCommon(){
        TryLendV2Resp lendV2Resp = new TryLendV2Resp();
        // 场景一
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp =
                new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendRiskBlockResp.setRiskRespCode("BLK003-0");
        lendRiskBlockResp.setRbDeregulationDate("20222-03-15");
        when(hbloandealLoanMapService.heavyRiskQuit(Mockito.any())).thenReturn(lendV2Resp);
        TryLendV2Resp result =lendBlockService.dealForceBlock("uid",lendRiskBlockResp);


    }

    @Test
    public void dealRiskBlock() {
        when(lendV2CacheService.getAccountType(Mockito.any())).thenReturn("heavy");
        TryLendV2Req req = new TryLendV2Req();
        req.setUid("uid");
        req.setLoanLifeToken("setLoanLifeToken");
        req.setBizType("setBizType");
        req.setIsOptionalSupplement(true);
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        SupplementCommonBo supplementCommonBo = new SupplementCommonBo();
        supplementCommonBo.setLoanSupplementUniqueId("setLoanSupplementUniqueId");
        when(riskBlockDealService.dealRiskBlock(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(supplementCommonBo);
        LendPrepositionRecord record = new LendPrepositionRecord();
        record.setUid("uid");
        when(recordService.queryRecord()).thenReturn(record);
        TryLendV2Resp resp = new TryLendV2Resp();
        resp.setNextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
        when(riskBlockSupportService.dealLendRiskBlockType(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(resp);
        TryLendV2Resp result = lendBlockService.dealRiskBlock(req,lendRiskBlockResp);
        Assert.assertEquals(result.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
    }

    @Test
    public void filterGetRiskItems() {
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setReason("reason");
        executionItemV2.setType("Type");
        executionItemV2List.add(executionItemV2);
        List<ExecutionItemV2> result = lendBlockService.filterGetRiskItems(executionItemV2List);
        Assert.assertEquals(result.get(0).getType(), "Type");
    }

    @Test
    public void isSupportContact() {
        when(lendSupplementGrayUtils.getPreRiskContactSupplement()).thenReturn(1);
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(BlockSupplementInfoType.CONTACT_INFO.name());
        executionItemV2.setType("Type");
        executionItemV2List.add(executionItemV2);
        Boolean result = lendBlockService.isSupportContact(executionItemV2List);
        Assert.assertEquals(result, Boolean.TRUE);
    }

    @Test
    public void isSupportRiskAndBlock() {
        when(lendSupplementGrayUtils.getSupportRiskAndBlockSupplement()).thenReturn(0);
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(BlockSupplementInfoType.CONTACT_INFO.name());
        executionItemV2.setType("Type");
        executionItemV2List.add(executionItemV2);
        Boolean result = lendBlockService.isSupportRiskAndBlock(executionItemV2List,LendRiskBlockType.BLOCK.name());
        Assert.assertEquals(result, Boolean.FALSE);
    }

    @Test
    public void dealPostForceBlock() {
        Map<String, Map<String, RiskForceBlockAlertV2Info>> blockAlertInfo = Maps.newHashMap();
        RiskForceBlockAlertV2Info riskForceBlockAlertV2Info = new RiskForceBlockAlertV2Info();
        riskForceBlockAlertV2Info.setBlockMessage("setBlockMessage");
        riskForceBlockAlertV2Info.setBlockTitle("setBlockTitle");
        riskForceBlockAlertV2Info.setBlockButton("setBlockButton");
        riskForceBlockAlertV2Info.setButtonRedirect("setButtonRedirect");
        Map<String, RiskForceBlockAlertV2Info> riskForceBlockAlertV2InfoMap = Maps.newHashMap();
        riskForceBlockAlertV2InfoMap.put("default",riskForceBlockAlertV2Info);
        blockAlertInfo.put("BLK003-0",riskForceBlockAlertV2InfoMap);
        when(configs.getRiskBizForceBlockAlertV2InfoMap()).thenReturn(blockAlertInfo);
        when(forceBlockSupportService.queryOrderStatusKey(Mockito.any(),Mockito.any())).thenReturn(RISK_BLOCK_DEFAULT);
        TryLendV2Resp notApplyResp = TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP).build();
        LendPrepositionRecord record = new LendPrepositionRecord();
        record.setUid("uid");
        when(recordService.queryAllLendRecord(Mockito.any(),Mockito.any())).thenReturn(record);
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp =
                new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendRiskBlockResp.setRiskRespCode("BLK003-0");
        lendRiskBlockResp.setRbDeregulationDate("20222-03-15");
        LendSubmitResp.LendRiskBlockRespForLendSubmit submit  =
                JSON.parseObject(JSON.toJSONString(lendRiskBlockResp),LendSubmitResp.LendRiskBlockRespForLendSubmit.class);

        // 场景一
        ConfirmInfo confirmInfo = new ConfirmInfo();
        confirmInfo.setMessage("messageTest");
        notApplyResp.setConfirmInfo(confirmInfo);
        when(forceBlockSupportService.haveNotApply(Mockito.any(),Mockito.any())).thenReturn(notApplyResp);
        PreLendV2Resp preLendV2Resp = lendBlockService.dealPostForceBlock("uid",submit,"loanLifeToken");
        Assert.assertEquals(preLendV2Resp.getLendSubmitNextStep(), LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP);

        // 场景二
        when(forceBlockSupportService.haveNotApply(Mockito.any(),Mockito.any())).thenReturn(null);
        TryLendV2Resp tryLendV2Resp = new TryLendV2Resp();
        ConfirmInfo confirmInfo2 = new ConfirmInfo();
        confirmInfo2.setMessage("messageTest2");
        tryLendV2Resp.setConfirmInfo(confirmInfo2);
        tryLendV2Resp.setNextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
        when(forceBlockSupportService.confirmTip(Mockito.any())).thenReturn(tryLendV2Resp);
        PreLendV2Resp preLendV2nil = lendBlockService.dealPostForceBlock("uid",submit,"loanLifeToken");
        Assert.assertEquals(preLendV2nil.getLendSubmitNextStep(), LendSubmitNextStep.NEXT_STEP_BLOCK_CONFIRM_TOOLTIP);

        // 场景三
        when(forceBlockSupportService.haveNotApply(Mockito.any(),Mockito.any())).thenReturn(null);
        when(forceBlockSupportService.confirmTip(Mockito.any())).thenReturn(null);
        TryLendV2Resp tryLendV2Resp3 = new TryLendV2Resp();
        AlertInfo alertInfo = new AlertInfo();
        alertInfo.setMessage("messageTest");
        tryLendV2Resp3.setAlertInfo(alertInfo);
        tryLendV2Resp3.setNextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP);
        when(forceBlockSupportService.alertTip(Mockito.any())).thenReturn(tryLendV2Resp3);
        PreLendV2Resp preLendV2Alert = lendBlockService.dealPostForceBlock("uid",submit,"loanLifeToken");
        Assert.assertEquals(preLendV2Alert.getLendSubmitNextStep(), LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP);
    }

    @Test
    public void dealPostRiskBlock() {
        PreLendV2Req preLendV2Req = new PreLendV2Req();
        preLendV2Req.setUid("uid");
        preLendV2Req.setLoanLifeToken("setLoanLifeToken");
        when(lendV2CacheService.getBizType(Mockito.any())).thenReturn("CASH");
        when(lendV2CacheService.getAccountType(Mockito.any())).thenReturn("heavy");
        List<ExecutionItem> needSupplementItems = Lists.newArrayList();
        ExecutionItem item =  ExecutionItem.builder().type("type").build();
        needSupplementItems.add(item);
        when(riskBlockSupportService.conversionToOldItem(Mockito.any())).thenReturn(needSupplementItems);
        SupplementBlockInfo needSupplementBlockInfo = new SupplementBlockInfo();
        needSupplementBlockInfo.setBizType("CASH");
        when(riskBlockSupportService.buildPostSupplementBlock(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(needSupplementBlockInfo);
        SupplementCommonBo supplementCommonBo = new SupplementCommonBo();
        supplementCommonBo.setLoanSupplementUniqueId("setLoanSupplementUniqueId");
        when(riskBlockDealService.dealRiskBlock(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(supplementCommonBo);
        PreLendV2Resp resp = new PreLendV2Resp();
        resp.setNextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
        when(riskBlockSupportService.dealPostLendRiskBlockType(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(resp);
        LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp = new LendSubmitResp.LendRiskBlockRespForLendSubmit();
        lendRiskBlockResp.setExecutionItemV2List(Lists.newArrayList());
        LendSubmitResp lendSubmitResp = new LendSubmitResp();
        lendSubmitResp.setAssetBank("assetBank");
        PreLendV2Resp result = lendBlockService.dealPostRiskBlock(preLendV2Req,lendRiskBlockResp,lendSubmitResp,"LOAN");
        Assert.assertEquals(result.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
    }

    @Test
    public void buildPreRecordForBlock(){
        String loanLifeToken = UUID.randomUUID().toString();
        String reasonDesc = "reasonDesc";
        String code = "code";
        String rbDays = "rbDays";
        // 场景一
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        lendBlockService.buildPreRecordForBlock(TRY_LEND_RECORD_ALL,loanLifeToken,reasonDesc,code,rbDays);
        // 场景二
        when(recordService.queryAllLendRecord(Mockito.any(),Mockito.any())).thenReturn(new LendPrepositionRecord());
        lendBlockService.buildPreRecordForBlock(PRE_LEND_RECORD_ALL,loanLifeToken,reasonDesc,code,rbDays);
    }

}
