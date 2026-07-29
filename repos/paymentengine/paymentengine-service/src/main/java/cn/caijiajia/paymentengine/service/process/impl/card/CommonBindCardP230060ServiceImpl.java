package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.MessageTopic;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.msg.BindDefaultCardMsg;
import cn.caijiajia.paymentengine.domain.bo.card.*;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.card.ICardFeatureService;
import cn.caijiajia.paymentengine.service.card.IDefaultCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.service.producer.MsgProducer;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 记录卡特征
 * @author: wuqingwu
 * @create: 2021/12/06 14:15
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230060)
public class CommonBindCardP230060ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardFeatureService cardFeatureService;
    @Autowired
    private FeatureKeyUtil featureKeyUtil;
    @Autowired
    private IDefaultCardService defaultCardService;
    @Autowired
    private MsgProducer msgProducer;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230060;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        CardTrans cardTrans = bindCardConfirmBo.getCardTrans();
        if(!cardTrans.getTransStatus().isSuccessStatus()){
            return createSuccessProcessResult();
        }
        //设置默认卡逻辑
        String featureKey = buildFeatureKey(cardTrans,bindCardConfirmBo.getVerifyInfo());
        if(StringUtils.isNotBlank(featureKey)){
            defaultCardService.bindDefaultCard(cardTrans.getUid(),cardTrans.getCardId(),featureKey);
            BindDefaultCardMsg bindDefaultCardMsg = BindDefaultCardMsg.builder()
                    .assetBank(BankEnum.SELF)
                    .busiType(cardTrans.getBusiType())
                    .cardChannel(cardTrans.getSystemNo())
                    .cardId(cardTrans.getCardId())
                    .uid(cardTrans.getUid())
                    .build();
            if(bindCardConfirmBo.getVerifyInfo().fetchExtInfo().isDockingDefaultCard()){
                bindDefaultCardMsg.setAssetBank(cardTrans.getAssetBank());
                bindDefaultCardMsg.setAssetId(cardTrans.getAssetId());
            }
            msgProducer.sendMessage(MessageTopic.PAYMENTENGINE_EXCHANGE_BIND_DEFAULTCARD,null,bindDefaultCardMsg);
        }
        //添加资方卡featureKey
        List<CardFeature> cardFeatureList = buildCardFeatureList(cardTrans, bindCardConfirmBo.getVerifyInfo());
        if(CollectionUtils.isEmpty(cardFeatureList)){
            return createSuccessProcessResult();
        }
        try {
            cardFeatureList.forEach(cardFeature -> {
                cardFeatureService.insert(cardFeature);
            });
        } catch (Exception e){
            bindCardConfirmContext.setHbCode(HBCode.HBCODE_DEFAULT_CODE.getCode());
            throw PEExceptionUtils.newServerException(HBCode.HBCODE_DEFAULT_CODE);
        }
        return createSuccessProcessResult();
    }

    /**
     * 获取默认卡featureKey
     */
    private String buildFeatureKey(CardTrans cardTrans, VerifyInfo verifyInfo) {
        if(verifyInfo.fetchExtInfo().isPaymentDefaultCard()){
            return featureKeyUtil.getReapyFeatureKey(cardTrans.getBusiType(),cardTrans.getSystemNo(),null,null);
        }
        if(verifyInfo.fetchExtInfo().isDockingDefaultCard()){
            return featureKeyUtil.getReapyFeatureKey(cardTrans.getBusiType(),cardTrans.getSystemNo(),cardTrans.getAssetBank(),cardTrans.getAssetId());
        }
        return null;
    }

    /**
     * 资方渠道绑卡时，添加资方卡featureKey
     */
    private List<CardFeature> buildCardFeatureList(CardTrans cardTrans, VerifyInfo verifyInfo) {
        List<CardFeature> cardFeatureList = Lists.newArrayList();
        if(TransChannelEnum.DOCKING == verifyInfo.getTransChannel()){
            String featureKey = featureKeyUtil.getBankFeatureKey(cardTrans.getBusiType(),cardTrans.getSystemNo(),cardTrans.getAssetBank(),cardTrans.getAssetId());
            CardFeature cardFeature = cardFeatureService.getByCardIdAndFeatureKey(cardTrans.getCardId(), featureKey,Boolean.TRUE);
            if(cardFeature == null){
                cardFeatureList.add(CardFeature.builder().cardId(cardTrans.getCardId()).uid(cardTrans.getUid())
                        .featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
            }
        }
        return cardFeatureList;
    }

}
