package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.impl.lend.resolver.AbstractCommonLendResolver;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author limingliang
 */
@Service
public class BlockedCodeReselectBankDecider extends AbstractSimpleLendApplyReselectBankDecider {

    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        List<String> codeList = getBlockedCodes(commonInput.getLendSource(), commonInput.getUid(), commonInput.getAccountType());
        if (CollectionUtils.isNotEmpty(codeList)) {
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.BLOCK_CODE_BLOCKED, StringUtils.join(codeList, ','))
            );
        }
        return buildPredicateOutputForPass();
    }


    /**
     * 由以下方法改造：
     * {@link AbstractCommonLendResolver#getBlockedCodes(java.lang.String, java.lang.String, java.lang.String)}
     */
    @SuppressWarnings("JavadocReference")
    private List<String> getBlockedCodes(String lendSource, String uid, String accountType) {
        ChannelBlockCodeResp channelBlockCodeResp = riskBizCoreService.getChannelBlockCodeResp(ChannelBlockCodeReq.builder()
                .accountType(accountType)
                .channel(LendSourceService.getChannel(lendSource))
                .uid(uid)
                .build());
        if (channelBlockCodeResp != null && CollectionUtils.isNotEmpty(channelBlockCodeResp.getCodeList())) {
            return channelBlockCodeResp.getCodeList();
        }
        return Lists.newArrayList();
    }

}
