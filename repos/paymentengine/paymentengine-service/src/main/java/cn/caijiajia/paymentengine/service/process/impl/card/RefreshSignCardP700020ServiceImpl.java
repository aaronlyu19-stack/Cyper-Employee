package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 更新数据
 *
 * @author: wuqingwu
 * @create: 2025/04/11 13:57
 */
@Slf4j
@Process(BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700020)
public class RefreshSignCardP700020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700020;
    }

    @Override
    public ProcessResult process(RefreshSignCardContext refreshSignCardContext) {
        RefreshSignCardReq refreshSignCardReq = refreshSignCardContext.getRefreshSignCardReq();
        List<CardTrans> cardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        //按照卡号分组
        Map<String, List<CardTrans>> cardTransByCardNoMap = cardTransList.stream().collect(Collectors.groupingBy(CardTrans::getCardNo, Collectors.toList()));
        Map<String, String> cardIdByCardNoMap = refreshSignCardContext.getCardIdByCardNoMap();

        //更新数据库
        cardTransByCardNoMap.forEach((cardNo,subCardTransList) -> {
            List<String> bizSerialList = subCardTransList.stream().map(CardTrans::getBizSerial).distinct().collect(Collectors.toList());
            cardTransService.updByBizSerialList(TransStatus.SUCCESS,cardIdByCardNoMap.get(cardNo),refreshSignCardReq.getUid(),bizSerialList);
        });

        List<CardTrans> finalCardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        //按照流水处理返回对象
        List<SignCardVo> signCardVoList = finalCardTransList.stream().map(cardTrans -> {
            return SignCardVo.builder()
                    .bizSerial(cardTrans.getBizSerial())
                    .cardId(cardTrans.getCardId())
                    .cardNo(cardTrans.getCardNo())
                    .build();
        }).collect(Collectors.toList());

        refreshSignCardContext.setSignCardVoList(signCardVoList);
        return createSuccessProcessResult();
    }
}
