package cn.caijiajia.fundcore.service.standard.imagechange;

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
 *  @desc  ：影像件变更入口
 *  @auth  ：mickey
 *  @date  ：2022/12/5
 **/
@Service
public class FundStandardImageChangeEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private String BANK = "bank";
    private String ASSET_ID = "assetId";

    private String UID = "uid";
    private String BIZ_SUPPORT = "bizSupport";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        /**
         * 主要完成策略调用前，输入项facts的设值
         */
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, lendTransBo.getBank());
        factsMap.put(ASSET_ID, lendTransBo.getLendForm().getAssetId());
        factsMap.put(UID, Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
        factsMap.put(BIZ_SUPPORT, BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name());

        //  以下两个输入项，组成一个授信前
        factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
        factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);

        processContext.addFacts(factsMap);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
