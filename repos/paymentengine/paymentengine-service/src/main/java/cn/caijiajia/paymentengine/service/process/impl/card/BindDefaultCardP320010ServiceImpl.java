package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.service.card.IDefaultCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 记录卡特征
 * @author: wuqingwu
 * @create: 2022/04/06 18:59
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P320010)
public class BindDefaultCardP320010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private IDefaultCardService defaultCardService;
    @Autowired
    private FeatureKeyUtil featureKeyUtil;

    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P320010;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        String featureKey = buildFeatureKey(bindDefaultCardBo);
        if(StringUtils.isBlank(featureKey)){
            bindDefaultCardContext.setHbCode(HBCode.BIND_CARD_CHANNEL_EMPTY_ERROR.getCode());
            return createErrorProcessResult(HBCode.BIND_CARD_CHANNEL_EMPTY_ERROR.getMsg());
        }
        defaultCardService.bindDefaultCard(bindDefaultCardBo.getUid(),bindDefaultCardBo.getCardId(),featureKey);
        return createSuccessProcessResult();
    }

    /**
     * 获取featureKey
     * @param bindDefaultCardBo
     * @return
     */
    private String buildFeatureKey(BindDefaultCardBo bindDefaultCardBo) {
        if(TransChannelEnum.PAYMENT == bindDefaultCardBo.getTransChannel()){
            return featureKeyUtil.getReapyFeatureKey(bindDefaultCardBo.getBusiType(),bindDefaultCardBo.getCardChannel(),null,null);
        }
        if(TransChannelEnum.DOCKING == bindDefaultCardBo.getTransChannel()){
            return featureKeyUtil.getReapyFeatureKey(bindDefaultCardBo.getBusiType(),bindDefaultCardBo.getCardChannel(),bindDefaultCardBo.getAssetBank(),bindDefaultCardBo.getAssetId());
        }
        return null;
    }
}
