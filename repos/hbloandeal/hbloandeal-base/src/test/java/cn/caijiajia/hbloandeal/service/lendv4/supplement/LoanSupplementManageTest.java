package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementSingleConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


public class LoanSupplementManageTest extends BaseMockTest {

    @InjectMocks
    private LoanSupplementManage loanSupplementManage;

    @Mock
    private Configs configs;

    @Mock
    private RiskBlockDealService riskBlockDealService;

    @Mock
    private SupplementLoanService supplementLoanService;

    @Mock
    private SupplementContactService contactService;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private SupplementListService supplementListService;

    @Mock
    private SupplementSingleService supplementSingleService;

    @Test
    public void dealLoanSupplement() {
        String uid = UUID.randomUUID().toString();
        TryLendV2Resp contactResp = new TryLendV2Resp();
        // 场景一
        contactResp.setNextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);
        when(contactService.supplementContact(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(contactResp);
        SupplementBlockInfo supplementInfo = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems = Lists.newArrayList();
        supplementItems.add(ExecutionItem.builder().code("CODE_TEST").type("TYPE_TEST").build());
        supplementInfo.setSupplementItems(supplementItems);
        TryLendV2Resp tryLendV2Resp = loanSupplementManage.dealLoanSupplement(uid, new SupplementLoanLogBo(), supplementInfo);
        Assert.assertEquals(tryLendV2Resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);

        // 场景二
        TryLendV2Resp tryLendV2Resp2 = loanSupplementManage.dealLoanSupplement(uid, new SupplementLoanLogBo(), null);
        Assert.assertNull(tryLendV2Resp2);

        // 场景三
        contactResp.setNextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC);
        TryLendV2Resp tryLendV2Resp3 = loanSupplementManage.dealLoanSupplement(uid, new SupplementLoanLogBo(), supplementInfo);
        Assert.assertNull(tryLendV2Resp3);

        // 场景四
        when(contactService.supplementContact(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        when(supplementSingleService.supplementSingle(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP).build());
        TryLendV2Resp tryLendV2Resp4 = loanSupplementManage.dealLoanSupplement(uid, new SupplementLoanLogBo(), supplementInfo);
        Assert.assertEquals(tryLendV2Resp4.getNextStep(), TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP);

        // 场景五
        supplementItems.add(ExecutionItem.builder().code("CODE_TEST_1").type("TYPE_TEST_1").build());
        when(supplementListService.supplementList(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP).build());
        TryLendV2Resp tryLendV2Resp5 = loanSupplementManage.dealLoanSupplement(uid, new SupplementLoanLogBo(), supplementInfo);
        Assert.assertEquals(tryLendV2Resp5.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
    }

    @Test
    public void buildSupplementToastInfo() {
        SupplementSingleConfig supplementSingleConfig = SupplementSingleConfig.builder()
                .message("message_test")
                .trackName("traceName_test")
                .url("utl_test")
                .h5Url("h5Url_test")
                .build();
        SupplementLoanLogBo logBo = SupplementLoanLogBo.builder().loanSupplementUniqueId(UUID.randomUUID().toString()).build();
        when(riskBlockDealService.getExtraSupplementInfo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.anyBoolean())).thenReturn("jumpUrl");
        when(lendV2CacheService.getH5LendBlockPostSign(Mockito.any())).thenReturn(true);
        ToastInfo toastInfo = loanSupplementManage.buildSupplementToastInfo(true, LoanSupplementItem.COMMON_INFO, logBo, supplementSingleConfig, new SupplementBlockInfo(), true);
        Assert.assertEquals(toastInfo.getUrl(), "jumpUrl");
        when(lendV2CacheService.getH5LendBlockPostSign(Mockito.any())).thenReturn(false);
        ToastInfo toastInfo1 = loanSupplementManage.buildSupplementToastInfo(true, LoanSupplementItem.COMMON_INFO, logBo, supplementSingleConfig, new SupplementBlockInfo(), true);
        Assert.assertEquals(toastInfo1.getUrl(), "jumpUrl");
    }

    @Test
    public void supplementUpperDegree() {
        SupplementUpperDegreeBo supplementUpperDegreeBo = SupplementUpperDegreeBo.builder().haveTimes(true).supplementSkipUpperLimit(2).build();
        when(riskBlockDealService.haveTimeInOptionItems(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(supplementUpperDegreeBo);
        SupplementBlockInfo supplementInfo = SupplementBlockInfo.builder().isOptionalSupplement(true).build();
        doNothing().when(riskBlockDealService).buildSupplementLoan(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.anyBoolean());
        doNothing().when(supplementLoanService).recordSupplementLoanInfo(Mockito.any());
        // 场景一
        SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegree("uid", new SupplementInLoaningConfig(), supplementInfo, new SupplementLoanLogBo(), BlockSupplementInfoType.CONTACT_INFO);
        Assert.assertNotNull(upperDegreeBo);
        // 场景二
        SupplementBlockInfo supplementInfo2 = SupplementBlockInfo.builder().isOptionalSupplement(false).build();
        SupplementUpperDegreeBo upperDegreeBo2 = loanSupplementManage.supplementUpperDegree("uid", new SupplementInLoaningConfig(), supplementInfo2, new SupplementLoanLogBo(), BlockSupplementInfoType.CONTACT_INFO);
        Assert.assertTrue(upperDegreeBo2.getHaveTimes());
        // 场景三
        SupplementUpperDegreeBo supplementUpperDegreeBo2 = SupplementUpperDegreeBo.builder().haveTimes(false).supplementSkipUpperLimit(2).build();
        when(riskBlockDealService.haveTimeInOptionItems(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(supplementUpperDegreeBo2);
        SupplementUpperDegreeBo upperDegreeBo3 = loanSupplementManage.supplementUpperDegree("uid", new SupplementInLoaningConfig(), supplementInfo2, new SupplementLoanLogBo(), BlockSupplementInfoType.CONTACT_INFO);
        Assert.assertNotNull(upperDegreeBo3);

    }

    @Test
    public void supplementUpperDegreeForList() {
        // 场景一
        SupplementUpperDegreeBo supplementUpperDegreeBo1 = SupplementUpperDegreeBo.builder().haveTimes(true).supplementSkipUpperLimit(2).build();
        when(riskBlockDealService.haveTimeInOptionItems(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(supplementUpperDegreeBo1);
        SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegreeForList("uid", new SupplementInLoaningConfig(), new SupplementLoanLogBo());
        Assert.assertTrue(upperDegreeBo.getHaveTimes());
        // 场景二
        SupplementUpperDegreeBo supplementUpperDegreeBo2 = SupplementUpperDegreeBo.builder().haveTimes(false).supplementSkipUpperLimit(2).build();
        when(riskBlockDealService.haveTimeInOptionItems(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(supplementUpperDegreeBo2);
        SupplementUpperDegreeBo upperDegreeBo2 = loanSupplementManage.supplementUpperDegreeForList("uid", new SupplementInLoaningConfig(), new SupplementLoanLogBo());
        Assert.assertNotNull(upperDegreeBo2);


    }
}
