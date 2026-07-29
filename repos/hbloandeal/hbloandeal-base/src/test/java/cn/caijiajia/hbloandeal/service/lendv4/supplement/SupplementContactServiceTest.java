package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.SupplementItemInfo;
import cn.caijiajia.hbloandeal.bo.SupplementListPageConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementContext;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementJumpInfoConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SupplementContactServiceTest extends BaseMockTest {

    @InjectMocks
    private SupplementContactService supplementContactService;

    @Mock
    private LoanSupplementManage loanSupplementManage;

    @Mock
    private RiskBlockDealService riskBlockDealService;

    @Mock
    private SupplementLoanService supplementLoanService;

    @Test
    public void supplementContact() {
        Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig = JSON.parseObject(toJsonString("mockData/SupplementInLoaningConfig.json"), new TypeReference<Map<LoanSupplementItem, SupplementInLoaningConfig>>() {
        });
        SupplementJumpInfoConfig supplementJumpInfoConfig = toObject("mockData/SupplementJumpInfoConfig.json", SupplementJumpInfoConfig.class);
        Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemTypeMap = JSON.parseObject(toJsonString("mockData/LoanSupplementItemTypeMap.json"), new TypeReference<Map<LoanSupplementItem, List<BlockSupplementInfoType>>>() {
        });
        SupplementListPageConfig supplementListPageConfig = toObject("mockData/SupplementListPageConfig.json", SupplementListPageConfig.class);
        Map<LoanSupplementItem, ExitInterceptInfo> exitInterceptInfoMap = JSON.parseObject(toJsonString("mockData/ExitInterceptInfoMap.json"), new TypeReference<Map<LoanSupplementItem, ExitInterceptInfo>>() {
        });
        Map<LoanSupplementItem, SupplementItemInfo> listSupplementItemMap = JSON.parseObject(toJsonString("mockData/ListSupplementItemMap.json"), new TypeReference<Map<LoanSupplementItem, SupplementItemInfo>>() {
        });

        SupplementContext supplementContext = SupplementContext.builder()
                .supplementInLoaningConfig(supplementInLoaningConfig)
                .supplementJumpInfoConfig(supplementJumpInfoConfig)
                .loanSupplementItemTypeMap(loanSupplementItemTypeMap)
                .supplementListPageConfig(supplementListPageConfig)
                .exitInterceptInfoMap(exitInterceptInfoMap)
                .listSupplementItemMap(listSupplementItemMap)
                .build();
        // 场景一
        SupplementBlockInfo supplementInfo = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems = Lists.newArrayList();
        supplementItems.add(ExecutionItem.builder().code(BlockSupplementInfoType.CONTACT_INFO.name()).type(ExecutionItemType.FORCE.name()).build());
        supplementInfo.setSupplementItems(supplementItems);

        SupplementLoanLogBo supplementLoanLogBo = SupplementLoanLogBo.builder().loanSupplementUniqueId("loanSupplementUniqueId_test").loanLifeToken("loanLifeToken_test").build();

        doNothing().when(riskBlockDealService).buildSupplementLoan(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyBoolean(),Mockito.anyBoolean());
        doNothing().when(supplementLoanService).recordSupplementLoanInfo(Mockito.any());

        TryLendV2Resp tryLendV2Resp = supplementContactService.supplementContact(UUID.randomUUID().toString(), supplementContext, supplementLoanLogBo, supplementInfo);
        Assert.assertEquals(tryLendV2Resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);

        // 场景二
        SupplementBlockInfo supplementInfo2 = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems2 = Lists.newArrayList();
        supplementItems2.add(ExecutionItem.builder().code(BlockSupplementInfoType.CONTACT_INFO.name()).type(ExecutionItemType.COMMON.name()).build());
        supplementInfo2.setSupplementItems(supplementItems2);

        SupplementUpperDegreeBo upperDegreeBo =  SupplementUpperDegreeBo.builder().haveTimes(true).build();
        when(loanSupplementManage.supplementUpperDegree(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(upperDegreeBo);

        TryLendV2Resp tryLendV2Resp2 = supplementContactService.supplementContact(UUID.randomUUID().toString(), supplementContext, supplementLoanLogBo, supplementInfo2);
        Assert.assertEquals(tryLendV2Resp2.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT);

        // 场景三
        SupplementUpperDegreeBo upperDegreeBo1 =  SupplementUpperDegreeBo.builder().haveTimes(false).build();
        when(loanSupplementManage.supplementUpperDegree(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(upperDegreeBo1);
        TryLendV2Resp tryLendV2Resp3 = supplementContactService.supplementContact(UUID.randomUUID().toString(), supplementContext, supplementLoanLogBo, supplementInfo2);
        Assert.assertEquals(tryLendV2Resp3.getNextStep(), TryLendV2NextStep.NEXT_STEP_LEND_LOGIC);

        // 场景四
        SupplementBlockInfo supplementInfo3 = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems3 = Lists.newArrayList();
        supplementItems3.add(ExecutionItem.builder().code(BlockSupplementInfoType.CONTACT_INFO.name()).type(ExecutionItemType.COMMON.name()).build());
        supplementItems3.add(ExecutionItem.builder().code(BlockSupplementInfoType.IDENTIFICATION_INFO.name()).type(ExecutionItemType.FORCE.name()).build());
        supplementInfo3.setSupplementItems(supplementItems3);
        when(loanSupplementManage.supplementUpperDegreeForList(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(SupplementUpperDegreeBo.builder().haveTimes(true).build());
        TryLendV2Resp tryLendV2Resp4 = supplementContactService.supplementContact(UUID.randomUUID().toString(), supplementContext, supplementLoanLogBo, supplementInfo3);
        Assert.assertNull(tryLendV2Resp4);

        // 场景五
        SupplementBlockInfo supplementInfo4 = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems4 = Lists.newArrayList();
        supplementItems4.add(ExecutionItem.builder().code(BlockSupplementInfoType.CONTACT_INFO.name()).type(ExecutionItemType.FORCE.name()).build());
        supplementItems4.add(ExecutionItem.builder().code(BlockSupplementInfoType.IDENTIFICATION_INFO.name()).type(ExecutionItemType.FORCE.name()).build());
        supplementInfo4.setSupplementItems(supplementItems4);


        TryLendV2Resp tryLendV2Resp5 = supplementContactService.supplementContact(UUID.randomUUID().toString(), supplementContext, supplementLoanLogBo, supplementInfo4);
        Assert.assertNull(tryLendV2Resp5);


    }
}
