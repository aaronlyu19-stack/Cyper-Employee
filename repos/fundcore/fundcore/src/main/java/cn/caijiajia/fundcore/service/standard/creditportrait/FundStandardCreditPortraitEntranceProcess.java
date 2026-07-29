package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 *  @desc  ：联合建模 征信准入 入口类
 *  @auth  ：majc
 *  @date  ：2023/9/12
 **/
@Service
public class FundStandardCreditPortraitEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private String BANK = "bank";
    private String ASSET_ID = "assetId";

    private String UID = "uid";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        /**
         * 主要完成策略调用前，输入项facts的设值
         */
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, lendTransBo.getBank());
        factsMap.put(ASSET_ID, lendTransBo.getLendForm().getAssetId());
        factsMap.put(UID, Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));

        // 执行场景
        factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
        // 直接阶段,前后
        factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
        factsMap.put(BizFlowFactsConstants.CUSTOMER_ACTION_PHASE_KEY, BizSupportEnum.CREDIT_PORTRAIT);

        processContext.addFacts(factsMap);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
