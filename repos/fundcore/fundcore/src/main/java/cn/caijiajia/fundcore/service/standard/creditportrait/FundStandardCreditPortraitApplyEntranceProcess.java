package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

/**
 * @desc ：联合建模 征信准入 申请入口类
 * @auth ：majc
 * @date ：2023/9/12
 **/
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardCreditPortraitApplyEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 流水号生成
        String seqNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.CREDIT_PORTRAIT);

        String creditScene = lendTransBo.getDataJson().getString("creditScene");

        lendTransBo.getLendProcess().setPortraitApplyNo(seqNo);
        lendTransBo.getDataJson().put(PORTRAIT_APPLY_NO, seqNo);
        // 如果订单号不为空，则订单号为lawId存储,增加判断不属于小贷授信的场景
        if (StringUtils.isBlank(creditScene) && lendTransBo.getLendForm() != null && StringUtils.isNotBlank(lendTransBo.getLendForm().getStageOrderNo())) {
            creditPortraitService.saveCreditPortrait(lendTransBo, lendTransBo.getLendForm().getStageOrderNo(), seqNo);
            return createSuccessProcessResult();
        }

        creditPortraitService.updateApplyNo(seqNo, lendTransBo.getBizSerial());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
