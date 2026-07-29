package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.configuration.BocConfigs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyResult;
import cn.caijiajia.lendengine.util.Args;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 余额代偿借款
 *
 * @Auther: houjun
 * @Date: 2018/5/17 18:31
 * @Description:
 */
@Service("btLendResolver")
@Slf4j
public class BTLendResolver extends AbstractCommonLendResolver {

    @Override
    public LendApplyResult submitLendApply(LendApplyInput input) {
        LendApplyResult lendApplyResult = super.submitLendApply(input);
        doBankAndContract4Client(lendApplyResult, input.getAssetBank());
        return lendApplyResult;
    }

    @Override
    protected void checkForSubmitLendApply(LendApplyInput input) {
        super.checkForSubmitLendApply(input);

        Args.notNull(input.getLendCardId(), "lendCardId");
    }

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.BALANCE_TRANSFER;
    }

    /**
     * 合同和银行是否展示逻辑:客户端是否展示
     *
     * @param lendApplyResult
     */
    private void doBankAndContract4Client(LendApplyResult lendApplyResult, String assetBank) {
        lendApplyResult.setNeedSelectContract(true);
        lendApplyResult.setNeedShowAssetBank(true);
        Map<String, BocConfigs.PreLendContractAndBankConf> conf = configs.getBocConfigs().getPreLendContractAndBankConf();
        if (assetBank != null && MapUtils.isNotEmpty(conf) && conf.get(assetBank) != null) {
            lendApplyResult.setNeedSelectContract(conf.get(assetBank).getContract());
            lendApplyResult.setNeedShowAssetBank(conf.get(assetBank).getBank());
        }
    }
}
