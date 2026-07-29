package cn.caijiajia.lendengine.lendapply.service.predicate.impl.reselectbank;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 适用流程：闪付重路由资方
 *
 * @author liMingLiang
 */
@Service
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class LightAssetDefender implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();

        if (facadeFundConfigClient.userAccTypeCode(commonInput.getBank()) == UserAccTypeCode.LIGHT_ASSET) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.LIGHT_ASSET_BANK_ABANDON);
        }
        return buildPredicateOutputForPass();
    }
}
