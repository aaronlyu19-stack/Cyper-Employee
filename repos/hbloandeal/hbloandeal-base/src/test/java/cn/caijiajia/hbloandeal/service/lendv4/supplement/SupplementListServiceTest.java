package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.SupplementItemInfo;
import cn.caijiajia.hbloandeal.bo.SupplementListPageConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementContext;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementJumpInfoConfig;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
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

import static org.mockito.Mockito.when;


public class SupplementListServiceTest extends BaseMockTest {


    @InjectMocks
    private SupplementListService supplementListService;

    @Mock
    private RiskBlockDealService riskBlockDealService;

    @Mock
    private SupplementLoanService supplementLoanService;

    @Mock
    private LoanSupplementManage loanSupplementManage;

    @Test
    public void supplementList() {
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
        SupplementBlockInfo supplementInfo = new SupplementBlockInfo();
        List<ExecutionItem> supplementItems = Lists.newArrayList();
        supplementItems.add(ExecutionItem.builder().code(BlockSupplementInfoType.IDENTIFICATION_INFO.name()).type(ExecutionItemType.FORCE.name()).build());
        supplementInfo.setSupplementItems(supplementItems);
        when(riskBlockDealService.getExtraSupplementInfo(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyBoolean(),Mockito.anyBoolean())).thenReturn("JUMP_URL");
        when(riskBlockDealService.getSuppleMessage(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn("message");
        SupplementLoanLogBo supplementLoanLogBo = new SupplementLoanLogBo();
        supplementLoanLogBo.setLoanSupplementUniqueId("LoanSupplementUniqueId");
        TryLendV2Resp tryLendV2Resp = supplementListService.supplementList("uid", supplementContext, supplementLoanLogBo, supplementInfo);
        Assert.assertNotNull(tryLendV2Resp);
    }
}