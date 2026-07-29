package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 资方配置校验
 * 适用流程：电商
 * 不适用流程：闪付
 *
 * @author liMingLiang
 */
@Service
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class BankCompleteByFundConfigDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    protected FacadeFundConfigClient fundConfigClient;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (StringUtils.isBlank(commonInput.getBank()) || StringUtils.isBlank(commonInput.getAssetId())) {
            LogMonitorUtil.log(LogMonitorUtil.FUNDCORE_STATUS_NOT_FOUND, () -> {
                Map<String, Object> map = new HashMap<>();
                map.put("uid", commonInput.getUid());
                map.put("times", 1);
                return map;
            });
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.ASSET_BANK_EMPTY);
        }

        boolean completed = fundConfigClient.fundConfigComplete(commonInput.getBank(), commonInput.getAssetId());
        if (!completed) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH,
                    commonInput.getBank() + " - " + commonInput.getAssetId());
        }

        return buildPredicateOutputForPass();
    }
}
