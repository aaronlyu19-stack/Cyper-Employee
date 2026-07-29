package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.bo.CardRelationBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 设置卡绑定关系
 * @author: wuqingwu
 * @create: 2024/08/11 10:36
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230070)
public class CommonBindCardP230070ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230070;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        CardTrans cardTrans = bindCardConfirmBo.getCardTrans();
        if(!cardTrans.getTransStatus().isSuccessStatus()){
            return createSuccessProcessResult();
        }
        //设置卡绑定关系
        refreshCardRelation(bindCardConfirmBo);

        return createSuccessProcessResult();
    }

    /**
     * 设置卡绑定关系
     * @param bindCardConfirmBo 上下文对象
     */
    private void refreshCardRelation(BindCardConfirmBo bindCardConfirmBo) {
        CardTrans cardTrans = bindCardConfirmBo.getCardTrans();
        VerifyInfo verifyInfo = bindCardConfirmBo.getVerifyInfo();
        //设置资方绑定关系及资方默认卡
        if(TransChannelEnum.DOCKING == cardTrans.getTransChannel()) {
            CardRelationBo cardRelationBo = CardRelationBo.builder()
                    .uid(cardTrans.getUid())
                    .transSerial(cardTrans.getTransSerial())
                    .sceneCode(cardTrans.getSceneCode())
                    .systemNo(cardTrans.getSystemNo())
                    .assetBank(cardTrans.getAssetBank())
                    .assetId(cardTrans.getAssetId())
                    .cardId(cardTrans.getCardId())
                    .assetDefaultCard(verifyInfo.fetchExtInfo().isDockingDefaultCard() ? Boolean.TRUE : null)
                    .build();
            customerCenterFeignClient.updateCardRelation(cardRelationBo);
            return;
        }

        Boolean needFundRelation = (Boolean) cardTrans.getExtInfo().getOrDefault(CommonConst.NEED_FUND_RELATION,false);
        //设置数禾渠道默认卡  或者  需要记录资方绑定关系
        if(verifyInfo.fetchExtInfo().isPaymentDefaultCard() || BooleanUtils.isTrue(needFundRelation)){
            CardRelationBo cardRelationBo = CardRelationBo.builder()
                    .uid(cardTrans.getUid())
                    .transSerial(cardTrans.getTransSerial())
                    .sceneCode(cardTrans.getSceneCode())
                    .systemNo(cardTrans.getSystemNo())
                    .cardId(cardTrans.getCardId())
                    .build();
            if(verifyInfo.fetchExtInfo().isPaymentDefaultCard()){
                cardRelationBo.setBusinessDefaultCard(Boolean.TRUE);
                cardRelationBo.setBusiType(cardTrans.getBusiType());
            }
            if(BooleanUtils.isTrue(needFundRelation)){
                cardRelationBo.setAssetBank(cardTrans.getAssetBank());
                cardRelationBo.setAssetId(cardTrans.getAssetId());
            }
            customerCenterFeignClient.updateCardRelation(cardRelationBo);
        }
    }

}
