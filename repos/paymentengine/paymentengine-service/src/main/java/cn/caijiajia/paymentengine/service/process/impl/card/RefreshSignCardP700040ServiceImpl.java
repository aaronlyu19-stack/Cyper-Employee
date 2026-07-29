package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 生成绑卡协议
 *
 * @author: wuqingwu
 * @create: 2025/04/11 13:58
 */
@Slf4j
@Process(BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700040)
public class RefreshSignCardP700040ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private IContractService contractService;

    @Override
    public String getName() {
        return BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700040;
    }

    @Override
    public ProcessResult process(RefreshSignCardContext refreshSignCardContext) {
        RefreshSignCardReq refreshSignCardReq = refreshSignCardContext.getRefreshSignCardReq();
        List<CardTrans> cardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        //按照卡号分组
        Map<String, List<CardTrans>> cardTransByCardNoMap = cardTransList.stream().collect(Collectors.groupingBy(CardTrans::getCardNo, Collectors.toList()));
        //同一张卡只需生成一张协议
        cardTransByCardNoMap.forEach((cardNo,subCardTransList) -> {
            subCardTransList.sort(Comparator.comparing(CardTrans::getCreatedAt));
            CardTrans cardTrans = subCardTransList.get(0);
            contractService.createCardContract(CardContractBo.builder()
                    .cardId(cardTrans.getCardId())
                    .certificateNo(cardTrans.getCertificateNo())
                    .transSerial(cardTrans.getTransSerial())
                    .uid(cardTrans.getUid())
                    .cardNo(cardTrans.getCardNo())
                    .cardChannel(cardTrans.getSystemNo().name())
                    .extInfo(MapUtil.buildHashMap(CommonConst.R_C, cardTrans.getSystemNo().name()))
                    .build());
        });
        return createSuccessProcessResult();
    }
}
