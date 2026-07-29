package cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.ILendApplyEntranceResolver;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyEntranceLightAssetResolver implements ILendApplyEntranceResolver {

    @Override
    public Set<BfLendApplyFlowEntranceEnum> entranceEnumSet() {
        return Sets.newHashSet(BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
    }

    @Override
    public void arrangeForEntranceInput(LendApplyCommitInput input) {
        Args.notNull(input.getBank(), "bank");
        Args.notNull(input.getAssetId(), "assetId");
        Args.notNull(input.getLendCardId(), "lendCardId");

        if (input.getCouponId() != null) {
            LELog.warn(log, null, () -> "轻资产流程暂不支持使用优惠券");
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, "轻资产流程暂不支持使用优惠券");
        }
    }
}
