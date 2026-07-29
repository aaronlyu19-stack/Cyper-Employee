package cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock;

import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class BankBizBlockV4ServiceTest {

    /**
     * 借款提交资金阻断补件接口通过编码
     */
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_PASS_CODE = "0";
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_BLOCK_CODE = "1";

    /**
     * 借款提交资金阻断补件接口补件项强制补件类型编码
     */
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_SUPPLEMENT_FORCE_CODE = "0";
    @InjectMocks
    private BankBizBlockV4Service bankBizBlockV4Service;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private ConfigFunctions configFunctions;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        LendRouteV4Config lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
        when(configFunctions.lendRouteV4Config()).thenReturn(lendRouteV4Config);
    }

    @Test
    public void testBankBizBlockForLendSubmit() {
        SupplementItemsResp supplementItemsResp = new SupplementItemsResp();
        Map<SupplementItemEnum, String> map = new HashMap<>();
        supplementItemsResp.setSupplementItems(map);
        supplementItemsResp.setBlockType(LEND_SUBMIT_SUPPLEMENT_BANK_PASS_CODE);
        when(bankGatewayProxyService.querySupplementItems(any())).thenReturn(supplementItemsResp);
        LendApplyInput lendApplyInput = new LendApplyInput();
        lendApplyInput.setUid("e44ff3ee-8864-4402-a417-f7d9997a24cc");
        lendApplyInput.setAssetBank("JDGOLDBAR");
        LendRiskBlockOutputForLendSubmit block = bankBizBlockV4Service.bankBizBlockForLendSubmit(lendApplyInput);
        Assert.assertTrue(StringUtils.equals(block.getRiskBlockType().name(), LendRiskBlockType.PASS.name()));
        lendApplyInput.setUid("e44ff3ee-8864-4402-a417-f7d9997a24cc");
        lendApplyInput.setAssetBank("JDGOLDBAR");
        map.put(SupplementItemEnum.IDENTIFICATION_INFO, "0");
        supplementItemsResp.setBlockType(LEND_SUBMIT_SUPPLEMENT_BANK_BLOCK_CODE);
        block = bankBizBlockV4Service.bankBizBlockForLendSubmit(lendApplyInput);
        assert (StringUtils.equals(block.getRiskBlockType().name(), LendRiskBlockType.BLOCK.name())
                && block.getExecutionItemV2List().size() == 1);
    }
}