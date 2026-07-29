package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @description: 参数处理
 * @author: wuqingwu
 * @create: 2021/11/04 20:11
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010001)
public class OneClickBindCardP010001ServiceImpl extends AbstractBizFlowServiceImpl {


    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010001;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyReq applyReq = oneClickBindCardContext.getOneClickBindCardApplyReq();
        if(StringUtils.isBlank(applyReq.getSubSceneCode())){
            applyReq.setSubSceneCode(CommonConst.DEFAULT);
        }
        OneClickBindCardApplyBo oneClickBindCardApplyBo = buildBo(applyReq);
        oneClickBindCardContext.setOneClickBindCardApplyBo(oneClickBindCardApplyBo);
        return createSuccessProcessResult();
    }

    private OneClickBindCardApplyBo buildBo(OneClickBindCardApplyReq applyReq) {
        return OneClickBindCardApplyBo.builder()
                .uid(applyReq.getUid())
                .bizSerial(applyReq.getBizSerial())
                .bankCode(applyReq.getBankCode())
                .userName(applyReq.getUserName())
                .cardType(applyReq.getCardType())
                .certificateType(applyReq.getCertificateType())
                .certificateNo(applyReq.getCertificateNo())
                .bankMobile(applyReq.getBankMobile())
                .transType(applyReq.getTransType())
                .subTransType(applyReq.getSubTransType())
                .sceneCode(applyReq.getSceneCode())
                .subSceneCode(applyReq.getSubSceneCode())
                .payChannel(applyReq.getPayChannel())
                .pageUrl(applyReq.getPageUrl())
                .requestSource(applyReq.getRequestSource())
                .extInfo(applyReq.getReqExtInfo())
                .assetBank(applyReq.getAssetBank())
                .assetId(applyReq.getAssetId())
                .build();
    }
}
