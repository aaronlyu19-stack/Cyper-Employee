package cn.caijiajia.lendengine.lendapply.service.route.selectbizflow;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.util.ExceptionUtils;

/**
 * @author limingliang
 */
public class BfLendApplyFlowSelector {

    private BfLendApplyFlowSelector() {
    }

    /**
     * bizFlow 业务流程「入口」 Key
     *
     * @param lendApplyEntranceEnum bizFlow业务流程入口枚举
     * @return bizFlow 业务流程「入口」 Key
     */
    public static BizFlowKeyEnum selectBizFlowEntranceKey(BfLendApplyFlowEntranceEnum lendApplyEntranceEnum) {
        switch (lendApplyEntranceEnum) {
            case LIGHT_ASSET:
                return BizFlowKeyEnum.LEND_APPLY_LIGHT_ASSET_COMMIT;
            case HEAVY_ASSET:
                return BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT;
            case DCP:
                return BizFlowKeyEnum.LEND_APPLY_ENJOY_PAY_COMMIT;
//            case ASSET_ACCESS:
//                return BizFlowKeyEnum.LEND_APPLY_ASSET_ACCESS_COMMIT;
            default:
                throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, lendApplyEntranceEnum);
        }
    }
}
