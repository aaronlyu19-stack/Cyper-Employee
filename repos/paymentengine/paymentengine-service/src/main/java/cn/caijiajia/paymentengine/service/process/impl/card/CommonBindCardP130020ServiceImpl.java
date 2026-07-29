package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.configuration.entity.HBCodeConfig;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.domain.bo.card.*;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.card.IBindCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 更新记录, 保存验证信息
 * @author: wuqingwu
 * @create: 2021/12/02 17:20
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130020)
public class CommonBindCardP130020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Autowired
    private IBindCardService bindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130020;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        BindCardResult bindCardResult = bindCardApplyBo.getBindCardResult();
        if(!bindCardResult.getResult().isSuccessStatus()){

            Integer hbCode = null;
            if(TransChannelEnum.PAYMENT  == bindCardApplyBo.getTransChannel()){
                hbCode = configFunctions.convert2HBCode(StringUtils.isBlank(bindCardResult.getChannelCode()) ? null : Integer.parseInt(bindCardResult.getChannelCode()), bindCardResult.getMessage(),HBCodeType.PAYMENT_COMMON_BIND_CARD);
            } else {
                hbCode = configFunctions.convertHBCodeBymessage(bindCardResult.getMessage(), HBCodeType.DOCKING_COMMON_BIND_CARD);
            }
            bindCardApplyContext.setHbCode(hbCode);
            throw PEExceptionUtils.newServerException(hbCode, bindCardResult.getMessage());
        }
        bindCardService.dealBindCardVerifyInfo(buildCardTrans(bindCardApplyBo),buildVerifyInfo(bindCardApplyBo));
        return createSuccessProcessResult();
    }

    private VerifyInfo buildVerifyInfo(BindCardApplyBo bindCardApplyBo) {
        BindCardResult bindCardResult = bindCardApplyBo.getBindCardResult();
        VerifyExtInfo extInfo = VerifyExtInfo.builder()
                .paymentDefaultCard(bindCardApplyBo.isPaymentDefaultCard())
                .dockingDefaultCard(bindCardApplyBo.isDockingDefaultCard())
                .paymentSendVcodeForFailed(bindCardApplyBo.getPaymentSendVcodeForFailed())
                .build();

        return VerifyInfo.builder()
                .uid(bindCardApplyBo.getUid())
                .verifySerial(bindCardResult.getVerifySerial())
                .transSerial(bindCardApplyBo.getTransSerial())
                .verifyType(bindCardApplyBo.getVerifyType())
                .verifyToken(bindCardResult.getVerifyToken())
                .transChannel(bindCardApplyBo.getTransChannel())
                .assetBank(bindCardApplyBo.getAssetBank())
                .assetId(bindCardApplyBo.getAssetId())
                .verifyStatus(VerifyStatusEnum.PRE_VERIFY)
                .extInfo(extInfo)
                .build();
    }

    private CardTrans buildCardTrans(BindCardApplyBo bindCardApplyBo) {
        return CardTrans.builder()
                .submitAt(bindCardApplyBo.getSubmitAt())
                .finishedAt(bindCardApplyBo.getFinishedAt())
                .transSerial(bindCardApplyBo.getTransSerial())
                .transStatus(TransStatus.PROCESSING)
                .transChannel(bindCardApplyBo.getTransChannel())
                .build();
    }
}
