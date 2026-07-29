package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.bo.CardRelationBo;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.IDefaultCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 客户中心设置默认卡
 * @author: wuqingwu
 * @create: 2024/08/11 14:21
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P320020)
public class BindDefaultCardP320020ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P320020;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        //新逻辑，绑卡关系写入客户中心
        if(!configFunctions.checkCardToCustomercenterGrayUid(CommonConst.DEFAULT_RELATION_CARD,bindDefaultCardBo.getUid())){
            return createSuccessProcessResult();
        }
        //设置卡关系对象
        CardRelationBo cardRelationBo = CardRelationBo.builder()
                .uid(bindDefaultCardBo.getUid())
                .cardId(bindDefaultCardBo.getCardId())
                .transSerial(bindDefaultCardContext.getBizControlSerial())
                .build();
        //数禾默认卡
        if(TransChannelEnum.PAYMENT == bindDefaultCardBo.getTransChannel()){
            cardRelationBo.setBusinessDefaultCard(Boolean.TRUE);
            cardRelationBo.setBusiType(bindDefaultCardBo.getBusiType());
            cardRelationBo.setSystemNo(bindDefaultCardBo.getCardChannel());
        }
        //资方默认卡
        if(TransChannelEnum.DOCKING == bindDefaultCardBo.getTransChannel()){
            cardRelationBo.setAssetDefaultCard(Boolean.TRUE);
            cardRelationBo.setAssetBank(bindDefaultCardBo.getAssetBank());
            cardRelationBo.setAssetId(bindDefaultCardBo.getAssetId());
            cardRelationBo.setSystemNo(bindDefaultCardBo.getCardChannel());
        }
        customerCenterFeignClient.updateCardRelation(cardRelationBo);
        return createSuccessProcessResult();
    }
}
