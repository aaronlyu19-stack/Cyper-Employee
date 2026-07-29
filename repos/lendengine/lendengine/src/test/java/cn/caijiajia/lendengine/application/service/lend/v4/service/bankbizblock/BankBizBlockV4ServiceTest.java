package cn.caijiajia.lendengine.application.service.lend.v4.service.bankbizblock;

import cn.caijiajia.lendengine.application.ApplicationTest;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock.BankBizBlockV4Service;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

public class BankBizBlockV4ServiceTest extends ApplicationTest {

    @Autowired
    private BankBizBlockV4Service bankBizBlockV4Service;

    @Autowired
    private TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Test
    @Ignore
    public void testBankBizBlockForLendSubmit() {
        LendApplyInput lendApplyInput = new LendApplyInput();
        Map<String, Integer> tcAssetTotalValue = tcInputMySqlService.getTcAssetTotalValue(true);
        System.out.println(JSON.toJSON(tcAssetTotalValue));
        Map<String, String> tcWeNaAssetMap = configFunctions.getWeNaScheduleFundsLimitWithLogMonitor();
        System.out.println(JSON.toJSON(tcWeNaAssetMap));
        lendApplyInput.setUid("bd7495b4-7ff0-448d-85ff-3b190abb78ba");
        lendApplyInput.setAssetBank("JDGOLDBAR");
        LendRiskBlockOutputForLendSubmit block = bankBizBlockV4Service.bankBizBlockForLendSubmit(lendApplyInput);
        Assert.assertTrue(StringUtils.equals(block.getRiskBlockType().name(), LendRiskBlockType.PASS.name()));
        lendApplyInput.setUid("e44ff3ee-8864-4402-a417-f7d9997a24cc");
        lendApplyInput.setAssetBank("JDGOLDBAR");
        block = bankBizBlockV4Service.bankBizBlockForLendSubmit(lendApplyInput);
        assert (StringUtils.equals(block.getRiskBlockType().name(), LendRiskBlockType.BLOCK.name()));

    }
}
