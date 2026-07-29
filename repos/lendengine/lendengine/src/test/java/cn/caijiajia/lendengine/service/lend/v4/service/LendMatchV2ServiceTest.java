package cn.caijiajia.lendengine.service.lend.v4.service;

import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 借款第一步单测（重资产）
 *
 * @author fuxiaofei
 * at 2022/4/24 5:08 下午
 */
public class LendMatchV2ServiceTest {

    @InjectMocks
    private LendMatchV2Service lendMatchV2Service;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private LendRouteV3Service lendRouteV3Service;

    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    private LendPropertyValidator validator = new LendPropertyValidator();

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private RiskBizBlockV4Service riskBizBlockV4Service;

    @Mock
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Mock
    private LendExecutionItemV4Repository lendExecutionItemV4Repository;

    private UserLimitAccount userLimitAccount;
    private LendMatchV2Input lendMatchV2Input;
    private String uid = "e0902022-cfa0-45e6-963e-de39fd3376f9";
    private String bizSerial = "test-0001";

    private String strategyJson = "{\"maxLend\":500000,\"minLend\":50000,\"repayTypeList\":[{\"cornerMark\":\"\",\"defaultRepay\":false,\"enable\":true,\"priority\":1,\"remark\":\"提前还款正常计息,综合年化成本{nominalCost}\",\"repayTypCode\":\"PLAN_REPAY\",\"repayTypName\":\"分期还款\",\"stageBoV3List\":[{\"cornerMark\":\"推荐\",\"defaultStage\":false,\"enable\":false,\"max\":500000,\"min\":50000,\"priority\":1,\"recommendRemark\":\"借款期限越长，还款压力越小\",\"stage\":12},{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":false,\"max\":500000,\"min\":50000,\"priority\":2,\"recommendRemark\":\"\",\"stage\":6},{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":false,\"max\":500000,\"min\":50000,\"priority\":3,\"recommendRemark\":\"3期单笔最高可借26000\",\"stage\":3}]}],\"resultStatus\":\"SUCCESS\",\"serviceFuseInfo\":{\"resultType\":\"NORMAL\"}}\n";

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        lendMatchV2Input = new LendMatchV2Input();
        setInput(AssetTypeEnum.HEAVY, BizTypeCode.CASH);
        userLimitAccount = new UserLimitAccount();
        setUserLimitAccount();
        LendRouteV4Config lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
        when(configFunctions.lendRouteV4Config()).thenReturn(lendRouteV4Config);
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(String.class), any(), any())).thenReturn(userLimitAccount);
        LendRiskBlockOutputForLendMatch lendMatch = new LendRiskBlockOutputForLendMatch();
        lendMatch.setRiskBlockType(LendRiskBlockType.PASS);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any())).thenReturn(lendMatch);
        CustomerStrategyV4Resp customerStrategyV4Resp = JSON.parseObject(strategyJson, CustomerStrategyV4Resp.class);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any())).thenReturn(customerStrategyV4Resp);

    }

    public void setInput(AssetTypeEnum assetType, BizTypeCode bizTypeCode) {
        lendMatchV2Input.setVersion("v2");
        lendMatchV2Input.setLendSource(LendSourceCode.HB.name());
        lendMatchV2Input.setLendType(LendTypeCode.LOAN);
        lendMatchV2Input.setBizType(bizTypeCode);
        lendMatchV2Input.setBizSerial(bizSerial);
        lendMatchV2Input.setUid(uid);
        lendMatchV2Input.setAssetType(assetType);
        lendMatchV2Input.setUserAccType(UserAccTypeCode.HEAVY_ASSET);
        lendMatchV2Input.setAccountType(BusinessTypeEnum.CASH.name());
    }

    public void setUserLimitAccount() {
        // {"accountNo":"0112121783404","availableLimit":500000,"businessType":"CASH","createdAt":1608284753000,"frozen":false,"limit":900000}
        userLimitAccount.setActualAccountType(UserAccTypeCode.HEAVY_ASSET.name());
        userLimitAccount.setAccountNo("0112121783404");
        userLimitAccount.setAvailableLimit(500000);
        userLimitAccount.setBusinessType(BusinessTypeEnum.CASH.name());
        userLimitAccount.setCreatedAt(new Date());
        userLimitAccount.setFrozen(false);
        userLimitAccount.setLimit(900000);
    }


    @Test
    public void testLendMatchV2() {
        LendMatchV2Output output = lendMatchV2Service.lendMatchV2(lendMatchV2Input);
        System.out.println(JSON.toJSONString(output));
        assert (output != null);
    }
}