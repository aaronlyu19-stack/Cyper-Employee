package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.card.common.resp.CardBriefsResp.CardBrief;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午6:37 2018/3/20
 * @Description: 绑定同一个人的卡, 未授信用户前后帮得卡必须身份证一致
 */
@Slf4j
@Service
public class CardV2BindSamePeopleNode implements ICardV2BindNode {

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2BindSamePeopleNode");

        List<CardBrief> cardBriefList = cardV2QueryService.getCardBriefListFromCard(ParameterThreadLocal.getUid(), null);
        if (CollectionUtils.isNotEmpty(cardBriefList) && !StringUtils.equals(cardBriefList.get(0).getCertificateNo(), cardV2BindReq.getIdNo())) {
            resultBo.setStatus(CardBindStatusEnum.FAILED);
            resultBo.setMessage(CardOperateConstants.NOT_SAME_PEOPLE_MSG);
        }

        return resultBo;
    }
}
