package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.client.delegator.CouponDelegator;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.AccountIntegrationAdaptService;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FunctionService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitOutput;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitOutputV2;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitServiceV2;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtilsTest;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyResult;
import cn.caijiajia.lendengine.service.lend.bo.UserLendData;
import cn.caijiajia.lendengine.service.lend.bo.UserLendDataInput;
import cn.caijiajia.lendengine.service.lend.v4.service.LendBizBlockService;
import cn.caijiajia.lendengine.service.networkproxy.NetworkProxyService;
import cn.caijiajia.lendengine.service.route.IRouteService;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CashLendResolverTest {

    @Mock
    protected LendengineFunctions lendengineFunctions;
    @Mock
    protected SafetyRpc safetyRpc;
    @Mock
    protected IAvailableLimitServiceV2 newAvailableLimitService;
    @Mock
    protected IStageService stageService;
    @Mock
    protected LendengineFunctions functions;
    @Mock
    protected IRouteService routeService;
    @Mock
    protected BlockCodeFeignClient blockCodeRpc;
    @InjectMocks
    private CashLendResolver cashLendResolver;
    @Mock
    private CouponDelegator couponRpc;
    @Mock
    private IAvailableLimitService availableLimitService;
    @Mock
    private BankgatewayConfplusService bankgatewayConfplusService;
    @Mock
    private FunctionService functionService;
    @Mock
    private AccountIntegrationAdaptService accountIntegrationAdaptService;
    @Mock
    private NetworkProxyService networkProxyService;
    @Mock
    private ProductConfigProvider productConfigProvider;
    @Mock
    private FacadeFundConfigClient facadeFundConfigClient;
    @Mock
    private LendBizBlockService lendBizBlockService;
    @Mock
    private Configs configs;
    private PFProductSubItem pfProductSubItem;

    @Before
    public void init() throws Exception {
        MockitoAnnotations.initMocks(this);
        when(lendengineFunctions.calcActualAccType(any(), any(), any(), any())).thenReturn("CASH");
        UserInfo userInfo = new UserInfo();
        userInfo.setAuditStatus(AuditStatus.ACCEPTED.toString());
        when(safetyRpc.getUserFromUserLoan(any(), any())).thenReturn(userInfo);
        when(safetyRpc.getCoupon(any())).thenReturn(new Coupon());
        CardBo cardBo = new CardBo();
        cardBo.setCardType(CardType.DEBIT.name());
        when(safetyRpc.getCardByCardId(any())).thenReturn(cardBo);
        when(safetyRpc.getAccount(any(), any())).thenReturn(new Account());
        AvailableLimitOutputV2 value = new AvailableLimitOutputV2();
        value.setAvailableLimit(1000000);
        when(newAvailableLimitService.calcAvailableLimit(any())).thenReturn(value);
        StageOutput stageOutput = new StageOutput();
        List<StageDom> stageDoms = new ArrayList<>();
        stageDoms.add(StageDom.builder().stage(6).min(5000).max(5000000).build());
        stageOutput.setStageList(stageDoms);
        when(stageService.calcStageList(any())).thenReturn(stageOutput);
        when(configs.getConfSwitch()).thenReturn(1);
        pfProductSubItem = new PFProductSubItem();
        pfProductSubItem.setMaxAmt(10000000);
        pfProductSubItem.setMinAmt(10000);
        when(productConfigProvider.pfProductSubItem(any(), any(), null, null)).thenReturn(Optional.of(pfProductSubItem));
        when(availableLimitService.calcAvailableLimit(any())).thenReturn(new AvailableLimitOutput());
    }

    @Test
    public void testSubmitLendApply() {
        LendApplyInput lendApplyInput = new LendApplyInput();
        lendApplyInput.setAssetBank("QINNOBANK");
        lendApplyInput.setAssetProductId("QINNOBANK_YNDF");
        lendApplyInput.setBizSerial("790625ca-2c48-4db1-85db-c8bef18ba556");
        lendApplyInput.setBizType(BizTypeCode.CASH);
        lendApplyInput.setLendAmount(150000);
        lendApplyInput.setLendCardId("3f876cba-31e8-4434-948b-5c28b12f6bb7");
        lendApplyInput.setLendSource(LendSourceCode.APP.name());
        lendApplyInput.setUid("c8a421c6-5057-4d9a-8ecf-b5e85cd0ebf7");
        lendApplyInput.setStage(6);
        lendApplyInput.setLendType(LendTypeCode.LOAN);
        lendApplyInput.setRepayCardId("3f876cba-31e8-4434-948b-5c28b12f6bb7");
        LendUtilsTest test = new LendUtilsTest();
        test.isLightAssetMock(false);
        LendApplyResult lendApplyResult = cashLendResolver.submitLendApply(lendApplyInput);
        assert (lendApplyResult != null);
        lendApplyInput.setLendType(LendTypeCode.PRELOAN);
        lendApplyResult = cashLendResolver.submitLendApply(lendApplyInput);
        assert (lendApplyResult != null);

        pfProductSubItem.setMaxAmt(20000);
        when(productConfigProvider.pfProductSubItem(any(), any(), null, null)).thenReturn(Optional.of(pfProductSubItem));
        try {
            cashLendResolver.submitLendApply(lendApplyInput);
            assert (false);
        } catch (Exception e) {
            e.printStackTrace();
            assert (true);
        }
    }

    @Test
    public void getUserLendDataTest() {
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("c8a421c6-5057-4d9a-8ecf-b5e85cd0ebf7");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource(LendSourceCode.APP.name());
        input.setFirstLend(true);
        input.setFlowSwitch(true);
        input.setBizSerial(UUID.randomUUID().toString());
        UserLendData userLendData = cashLendResolver.getUserLendData(input);
        assert (userLendData != null);
    }

}