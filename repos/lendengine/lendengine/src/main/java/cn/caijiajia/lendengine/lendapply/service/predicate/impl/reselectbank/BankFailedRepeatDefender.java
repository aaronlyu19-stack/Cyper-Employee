package cn.caijiajia.lendengine.lendapply.service.predicate.impl.reselectbank;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo.BankRoute.RouteBankInfo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.BankFailedRepeatPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ILendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 适用流程：重路由资方
 * 已经失败的资方处理
 *
 * @author liMingLiang
 */
@Service
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class BankFailedRepeatDefender implements ILendApplyDefenderForReselectBankService<BankFailedRepeatPredicateInput> {

    @Override
    public BankFailedRepeatPredicateInput assemblePredicateInputAfterReselectBank(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        BankFailedRepeatPredicateInput predicateInput = new BankFailedRepeatPredicateInput();
        assemblePredicateInputAfterReselectBankCommon(predicateInput, input, lendApplyBo);
        predicateInput.setLendFailedBankList(lendApplyBo.fetchBankRoute().getLendFailedBankList());
        return predicateInput;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(BankFailedRepeatPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (bankFailedRepeat(input.getLendFailedBankList(), commonInput)) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.ROUTE_BANK_REPEAT_FAILED_BANK);
        }

        return buildPredicateOutputForPass();
    }

    private boolean bankFailedRepeat(List<RouteBankInfo> lendFailedBankList, CommonLendApplyPredicateInput commonInput) {
        for (RouteBankInfo routeBankInfo : lendFailedBankList) {
            if (StringUtils.equals(commonInput.getBank(), routeBankInfo.getBank()) &&
                    StringUtils.equals(commonInput.getAssetId(), routeBankInfo.getAssetId())) {
                return true;
            }
        }
        return false;
    }
}
