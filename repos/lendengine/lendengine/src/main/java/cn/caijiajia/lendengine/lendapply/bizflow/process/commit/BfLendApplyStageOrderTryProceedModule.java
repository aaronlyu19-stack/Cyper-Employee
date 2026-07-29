package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LendTransExtendKey;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.TransStatusType;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendtrans.LendTransExtend;
import cn.caijiajia.loanutil.bo.CardBo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_TRY_PROCEED)
public class BfLendApplyStageOrderTryProceedModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private TransLogMsgAdapter transLogMsgAdapter;

    private static String buildLendTransExtendParams(String bank, String assetId, String stageOrderNo) {
        Map<String, String> lendTransExtendParams = Maps.newHashMap();
        lendTransExtendParams.put("assetId", assetId);
        lendTransExtendParams.put("orderNo", stageOrderNo);
        lendTransExtendParams.put("bank", bank);
        return JSON.toJSONString(lendTransExtendParams);
    }

    private static LendTransExtend buildLendTransExtend(String lendTransId, String lendTransExtendParams, String key) {
        return LendTransExtend.builder().
                lendTransId(lendTransId).
                key(key).
                value(lendTransExtendParams)
                .build();
    }

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        CardBo cardBo = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);

        LendApply lendApply = buildLendApplyForUpdate(lendApplyBo);
        List<LendTransExtend> lendTransExtendList = buildLendTransExtendList(input, lendApplyBo, lendApplyBo.getLendApplyNo());
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, cardBo, TransStatusType.LEND_UNKNOWN);
        lendTransExtendList.forEach(lendTransExtend -> transLogMsgAdapter.sendTransLogMsg(lendApplyBo, lendTransExtend));

        facadeLendApplySpecialRepository.updateLendApplyAfterCreateOrder(lendApply);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.PRE_LIGHT_LOAN, LendTypeCode.isLightPreLoan(input.getLendType()));

        return createSuccessProcessResult();
    }

    private LendApply buildLendApplyForUpdate(LendApplyBo lendApplyBo) {
        LendApply lendApply = new LendApply();
        lendApply.setLendApplyNo(lendApplyBo.getLendApplyNo());
        lendApply.setOrderNo(lendApplyBo.getStageOrderNo());
        lendApply.setApplyStatus(LendApplyStatus.confirmed);
        lendApply.setStatusDesc("创建订单成功,等待协议生成");
        return lendApply;
    }

    private List<LendTransExtend> buildLendTransExtendList(LendApplyCommitInput input, LendApplyBo lendApplyBo, String lendTransId) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        List<LendTransExtend> lendTransExtendList = Lists.newArrayList();
        // 无缝模式记录扩展表
        if (lendRecordDataBo.getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            String lendTransExtendParams = buildLendTransExtendParams(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId(), lendApplyBo.getStageOrderNo());
            lendTransExtendList.add(buildLendTransExtend(lendTransId, lendTransExtendParams, LendTransExtendKey.SEAMLESS_REPAY));
        }
        if (StringUtils.isNotBlank(input.getBizTypeTag())) {
            lendTransExtendList.add(buildLendTransExtend(lendTransId, input.getBizTypeTag(), LendTransExtendKey.BIZ_TYPE_TAG));
        }
        return lendTransExtendList;
    }
}
