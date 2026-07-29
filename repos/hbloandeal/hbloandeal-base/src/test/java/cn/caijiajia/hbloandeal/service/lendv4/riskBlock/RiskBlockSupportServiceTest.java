package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockAndLendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.RiskBlockPostResolver;
import cn.caijiajia.hbloandeal.service.lendv4.preLend.LendSubmitResolver;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskbizcore.common.bo.ContactSupplementResBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class RiskBlockSupportServiceTest extends BaseMockTest {

    @InjectMocks
    private RiskBlockSupportService riskBlockSupportService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private RiskBlockAndLendRouteResolver riskBlockAndLendRouteResolver;

    @Mock
    private LendBlockService lendBlockService;

    @Mock
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private LendSubmitResolver lendSubmitResolver;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private RiskBlockPostResolver riskBlockPostResolver;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private SupplementLoanService supplementLoanService;

    @Mock
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void buildPreRiskBlockSupplement() {
        // 场景一
        when(lendSupplementGrayUtils.getPreRiskContactSupplement()).thenReturn(1);
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode("code");
        executionItemV2.setType("type");
        executionItemV2List.add(executionItemV2);
        SupplementBlockInfo supplementBlockInfo = new SupplementBlockInfo();
        supplementBlockInfo.setBizType("bizType");
        riskBlockSupportService.buildPreRiskBlockSupplement("loanLifeToken", executionItemV2List, supplementBlockInfo);

        // 场景二
        ExecutionItemV2 executionItemPhone = new ExecutionItemV2();
        executionItemPhone.setCode(BlockSupplementInfoType.MOBILE_PHONE_INFO.name());
        executionItemPhone.setType(BlockSupplementInfoType.MOBILE_PHONE_INFO.name());
        executionItemV2List.add(executionItemPhone);
        ExecutionItemV2 executionItemContact = new ExecutionItemV2();
        executionItemContact.setCode(BlockSupplementInfoType.CONTACT_1.name());
        executionItemContact.setType(BlockSupplementInfoType.CONTACT_1.name());
        executionItemV2List.add(executionItemContact);
        when(lendSupplementGrayUtils.getPreRiskContactSupplement()).thenReturn(0);
        ContactSupplementResBo contactSupplementResBo = new ContactSupplementResBo();
        contactSupplementResBo.setForceContactCount(1);
        when(riskBlockAndLendRouteResolver.getContactItem(Mockito.any())).thenReturn(contactSupplementResBo);
        riskBlockSupportService.buildPreRiskBlockSupplement("loanLifeToken", executionItemV2List, supplementBlockInfo);
    }

    @Test
    public void dealLendRiskBlockType() {
        String uid = "uid";
        String loanLifeToken = UUID.randomUUID().toString();
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendRiskBlockResp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
        TryLendV2Resp supplementCommonBo = new TryLendV2Resp();
        supplementCommonBo.setNextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        supplementCommonBo.setAlertInfo(AlertInfo.builder().message("alertMessage").build());

        // 场景一
        when(lendBlockService.buildForceBlockInfo(Mockito.any(), Mockito.any())).thenReturn(null);
        TryLendV2Resp resp1 = riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, new LendPrepositionRecord());
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT, resp1.getNextStep());

        // 场景二
        TryLendV2Resp forceBlockInfo = new TryLendV2Resp();
        forceBlockInfo.setConfirmInfo(ConfirmInfo.builder().message("confirmMessage").build());
        when(lendBlockService.buildForceBlockInfo(Mockito.any(), Mockito.any())).thenReturn(forceBlockInfo);
        TryLendV2Resp resp2 = riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, new LendPrepositionRecord());
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT, resp2.getNextStep());

        // 场景三
        TryLendV2Resp alertBlockInfo = new TryLendV2Resp();
        alertBlockInfo.setAlertInfo(AlertInfo.builder().message("alertMessage").build());
        when(lendBlockService.buildForceBlockInfo(Mockito.any(), Mockito.any())).thenReturn(alertBlockInfo);
        TryLendV2Resp resp3 = riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, new LendPrepositionRecord());
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT, resp3.getNextStep());

        // 场景四
        when(riskBlockAndLendRouteResolver.contactSupplement(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        lendRiskBlockResp.setRiskBlockType(LendRiskBlockType.PASS.name());
        TryLendV2Resp resp4 = riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, new LendPrepositionRecord());
        Assert.assertNull(resp4);

        // 场景五
        when(riskBlockAndLendRouteResolver.contactSupplement(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(supplementCommonBo);
        TryLendV2Resp resp5 = riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, new LendPrepositionRecord());
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT, resp5.getNextStep());
    }

    @Test
    public void dealPostLendRiskBlockType() {
        String uid = UUID.randomUUID().toString();
        String loanLifeToken = UUID.randomUUID().toString();
        LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp = new LendSubmitResp.LendRiskBlockRespForLendSubmit();
        // 场景一
        lendRiskBlockResp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
        TryLendV2Resp supplementCommonBo = new TryLendV2Resp();
        supplementCommonBo.setNextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        PreLendV2Resp preLendV2Resp = JSON.parseObject(JSON.toJSONString(supplementCommonBo), PreLendV2Resp.class);
        when(modelMapper.map(Mockito.any(),Mockito.any())).thenReturn(preLendV2Resp);
        LendSubmitResp lendSubmitResp = new LendSubmitResp();
        lendSubmitResp.setAssetBank("BANK_TEST");
        lendSubmitResp.setAssetProductId("ASSET_TEST");
        PreLendV2Resp preLendV2Resp1 = riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, new PreLendV2Req());
        Assert.assertEquals(preLendV2Resp1.getNextStep(),TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        // 场景二
        TryLendV2Resp lendV2RespAlert = new TryLendV2Resp();
        AlertInfo alertInfo = new AlertInfo();
        alertInfo.setMessage("alertMessage");
        alertInfo.setTitle("alertTitle");
        lendV2RespAlert.setAlertInfo(alertInfo);
        when(lendBlockService.buildForceBlockInfo(Mockito.any(),Mockito.any())).thenReturn(lendV2RespAlert);
        PreLendV2Resp preLendV2Resp2 = riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, new PreLendV2Req());
        Assert.assertEquals(preLendV2Resp2.getNextStep(),TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        // 场景三
        TryLendV2Resp lendV2RespConfirm = new TryLendV2Resp();
        ConfirmInfo confirmInfo = new ConfirmInfo();
        confirmInfo.setMessage("alertMessage");
        confirmInfo.setTitle("alertTitle");
        lendV2RespConfirm.setConfirmInfo(confirmInfo);
        when(lendBlockService.buildForceBlockInfo(Mockito.any(),Mockito.any())).thenReturn(lendV2RespConfirm);
        PreLendV2Resp preLendV2Resp3 = riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, new PreLendV2Req());
        Assert.assertEquals(preLendV2Resp3.getNextStep(),TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        // 场景四
        lendRiskBlockResp.setRiskBlockType(LendRiskBlockType.PASS.name());
        when(lendSubmitResolver.buildTransactionCodeParams(Mockito.any(),Mockito.any())).thenReturn(PreLendV2Resp.TransactionCode.builder().build());
        supplementCommonBo.setSupplementSkipUpperLimit(4);
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode("code");
        executionItemV2.setType("type");
        executionItemV2List.add(executionItemV2);
        lendRiskBlockResp.setExecutionItemV2List(executionItemV2List);
        doNothing().when(lendPrepositionRecordService).recordSupplementType(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());
        PreLendV2Resp preLendV2Resp4 = riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, new PreLendV2Req());
        Assert.assertEquals(preLendV2Resp4.getLendSubmitNextStep().name(),"TRANSACTION_CODE");
        // 场景五
        supplementCommonBo.setNextStep(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP);
        PreLendV2Resp preLendV2Resp5 = riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, new PreLendV2Req());
        Assert.assertEquals(preLendV2Resp5.getNextStep(),TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
    }

    @Test
    public void preContactLendInfo() {
        String uid = UUID.randomUUID().toString();
        String loanLifeToken = UUID.randomUUID().toString();
        // 场景一
        when(cacheService.queryContactSupplement(Mockito.any())).thenReturn(null);
        TryLendV2Resp tryLendV2Resp1 = riskBlockSupportService.preContactLendInfo(uid, loanLifeToken, new TryLendV2Resp(), new TryLendV2Req());
        Assert.assertNull(tryLendV2Resp1.getLendInfo());
        // 场景二
        SupplementCommonBo commonBo = new SupplementCommonBo();
        commonBo.setLoanSupplementUniqueId(UUID.randomUUID().toString());
        when(cacheService.queryContactSupplement(Mockito.any())).thenReturn(commonBo);
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        LendMatchV2Resp matchV2Resp = new LendMatchV2Resp();
        matchV2Resp.setLendRiskBlockResp(null);
        when(cacheService.queryLendMatchV2(Mockito.any())).thenReturn(matchV2Resp);
        TryLendV2Resp tryLendV2Resp2 = riskBlockSupportService.preContactLendInfo(uid, loanLifeToken, new TryLendV2Resp(), new TryLendV2Req());
        Assert.assertNotNull(tryLendV2Resp2.getLoanSupplementUniqueId());
        // 场景三
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendRiskBlockResp.setRiskBlockType(LendRiskBlockType.PASS.name());
        matchV2Resp.setLendRiskBlockResp(lendRiskBlockResp);
        when(cacheService.queryLendMatchV2(Mockito.any())).thenReturn(matchV2Resp);
        TryLendV2Resp tryLendV2Resp3 = riskBlockSupportService.preContactLendInfo(uid, loanLifeToken, new TryLendV2Resp(), new TryLendV2Req());
        Assert.assertEquals(tryLendV2Resp3.getRiskBlockType(),LendRiskBlockType.PASS.name());
    }

    @Test
    public void buildPostSupplementBlock() {
        String loanLifeToken = UUID.randomUUID().toString();
        PreLendV2Req preLendV2Req = new PreLendV2Req();
        preLendV2Req.setLoanLifeToken(loanLifeToken);
        preLendV2Req.setIsOptionalSupplement(true);
        List<ExecutionItem> needSupplementItems = Lists.newArrayList();
        ExecutionItem executionItem = new ExecutionItem();
        executionItem.setCode((BlockSupplementInfoType.CONTACT_1.name()));
        executionItem.setType("type");
        needSupplementItems.add(executionItem);
        ContactSupplementResBo conSupBo = new ContactSupplementResBo();
        conSupBo.setForceContactCount(3);
        when(riskBlockAndLendRouteResolver.getContactItem(Mockito.any())).thenReturn(conSupBo);
        //doNothing().when(distributedLock).lock(Mockito.any());

        // 场景一
        when(riskBlockPostResolver.pickExeItem(Mockito.any(),Mockito.any())).thenReturn(Collections.emptyList());
        SpecialBlockBo specialBlockBo = new SpecialBlockBo();
        specialBlockBo.setChangeMobile(executionItem);
        when(cacheService.getLendBlockSpecialInfo(Mockito.any())).thenReturn(specialBlockBo);
        doNothing().when(supplementLoanService).recordSupplementLoanInfo(Mockito.any());
        SupplementBlockInfo supplementBlockInfo = riskBlockSupportService.buildPostSupplementBlock(preLendV2Req, "CASH", loanLifeToken, needSupplementItems, new SupplementLoanLogBo());
        Assert.assertNull(supplementBlockInfo);

        // 场景二
        List<ExecutionItem> executionItemList = Lists.newArrayList();
        ExecutionItem executionItem2 = new ExecutionItem();
        executionItem2.setCode((BlockSupplementInfoType.CONTACT_1.name()));
        executionItem2.setType("type");
        executionItemList.add(executionItem2);
        when(riskBlockPostResolver.pickExeItem(Mockito.any(),Mockito.any())).thenReturn(executionItemList);
        SupplementBlockInfo supplementBlockInfo2 = riskBlockSupportService.buildPostSupplementBlock(preLendV2Req, "CASH", loanLifeToken,needSupplementItems, new SupplementLoanLogBo());
        Assert.assertEquals(supplementBlockInfo2.getBizType(),"CASH");
    }
}