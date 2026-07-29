package cn.caijiajia.payment.service.merchpay.impl.process;

import java.util.List;
import java.util.stream.Collectors;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.BizCodeConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * 参数填充，bizCode配置信息，付款账号信息，收款账号信息
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400111)
public class MerchPayBizFlow400111ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IBizCodeService bizCodeService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();

        // 配置信息
        TransConfigInfoBo transConfigInfoBo = transConfigInfoBoFullParam(merchPayTransInfo);
        merchPayTransInfo.setTransConfigInfoBoFullParam(transConfigInfoBo);

        return createSuccessProcessResult();
    }

    @Override
    protected void refreshFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        processContext.addFact(BizFlowFactConstants.NEED_QUERY_ACCOUNT_BALANCE, merchPayTransInfo.isNeedQueryAccountBalance());
    }


    /**
     * TransConfigInfoBo 构建
     *
     * @param merchPayTransInfo
     * @return
     */
    private TransConfigInfoBo transConfigInfoBoFullParam(MerchPayTransInfo merchPayTransInfo) {

        // 交易配置信息
        TransConfigInfoBo transConfigInfoBo = new TransConfigInfoBo();
        // bizCode 配置信息
        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4BizCodeBizType(
                merchPayTransInfo.getBizCode(), merchPayTransInfo.getBizTypeEnumFullParam());
        List<BizCodeConfigInfoBo> bizCodeConfigInfoBoList = bizCodeConfigList.stream()
                .map(BizCodeConfigInfoBo::mapBizCodeConfig2This)
                .collect(Collectors.toList());
        transConfigInfoBo.setBizCodeConfigInfoBoList(bizCodeConfigInfoBoList);

        return transConfigInfoBo;
    }
}
