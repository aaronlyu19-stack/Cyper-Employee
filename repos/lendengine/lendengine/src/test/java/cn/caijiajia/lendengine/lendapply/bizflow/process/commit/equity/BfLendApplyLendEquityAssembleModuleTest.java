package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class BfLendApplyLendEquityAssembleModuleTest {

    @InjectMocks
    private BfLendApplyLendEquityAssembleModule module = new BfLendApplyLendEquityAssembleModule();

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Mock
    private BfBizResolverFactory bfBizResolverFactory;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testEquityCreatedProcess_SavesEquityAndUpdateExtension() {
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);
        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        LendApplyBo.EquityInfo equityInfo = mock(LendApplyBo.EquityInfo.class);
        LendApplyBo.Account account = mock(LendApplyBo.Account.class);

        Map<String, Object> extFieldMap = new HashMap<>();

        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(context.getInput()).thenReturn(input);
        when(input.getUid()).thenReturn("UID001");
        when(input.getLendSource()).thenReturn(LendSourceCode.HB.name());
        when(lendApplyBo.fetchEquityInfo()).thenReturn(equityInfo);
        when(equityInfo.getEquityOrderNo()).thenReturn("EQUITY_ORDER_001");
        when(equityInfo.getEquityProductCd()).thenReturn("EQUITY_PRODUCT_001");
        when(equityInfo.getEquityValue()).thenReturn(100);
        when(lendApplyBo.getStageOrderNo()).thenReturn("ORDER001");
        when(lendApplyBo.getParentBizSerial()).thenReturn("BIZ001");
        when(lendApplyBo.getAccount()).thenReturn(account);
        when(account.getProductCd()).thenReturn("PRODUCT001");
        when(lendApplyBo.getLendApplyNo()).thenReturn("APPLY001");
        when(lendApplyBo.getExtField()).thenReturn(extFieldMap);

        // Mock the pricing service
        when(loanCorePricingProxyService.safetyFetchRiskPricing(anyString(), anyString(), anyInt(), any(String.class)))
                .thenReturn("23.99");

        module.equityUsedProcess(context);

        verify(facadeLendApplySpecialRepository, times(1)).updateLendApplyExtensionBySerial(eq("BIZ001"), eq(extFieldMap));

        // Verify extension fields
        assertEquals("23.99", extFieldMap.get(LendExtFieldEnum.RISK_PRICING.getKey()));
        assertEquals(Boolean.TRUE, extFieldMap.get(LendExtFieldEnum.USED_EQUITY.getKey()));
    }
}