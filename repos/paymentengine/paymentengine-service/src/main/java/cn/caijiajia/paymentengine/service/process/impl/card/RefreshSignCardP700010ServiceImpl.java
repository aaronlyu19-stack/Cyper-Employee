package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.UserInfoBO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户中心绑卡
 *
 * @author: wuqingwu
 * @create: 2025/04/11 11:36
 */

@Slf4j
@Process(BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700010)
public class RefreshSignCardP700010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;


    @Override
    public String getName() {
        return BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700010;
    }

    @Override
    public ProcessResult process(RefreshSignCardContext refreshSignCardContext) {
        RefreshSignCardReq refreshSignCardReq = refreshSignCardContext.getRefreshSignCardReq();
        List<CardTrans> cardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        UserInfoBO userInfo = customerCenterFeignClient.getUserInfo(refreshSignCardContext.getUid());
        //校验uid是否存在
        if(userInfo == null){
            refreshSignCardContext.setHbCode(HBCode.USER_INFO_EMPTY_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.USER_INFO_EMPTY_ERROR);
        }
        //按照卡号分组
        Map<String, List<CardTrans>> cardTransByCardNoMap = cardTransList.stream().collect(Collectors.groupingBy(CardTrans::getCardNo, Collectors.toList()));
        Map<String, String> cardIdByCardNoMap = Maps.newHashMap();
        //按照卡号循环，同一张卡只需要帮一次即可
        cardTransByCardNoMap.forEach((cardNo,subCardTransList) -> {
            subCardTransList.sort(Comparator.comparing(CardTrans::getCreatedAt));
            CardTrans cardTrans = subCardTransList.get(0);

            //创建绑卡请求
            CardPutResp cardPutResp = customerCenterFeignClient.createCard(CreateCardBo.builder()
                    .uid(refreshSignCardReq.getUid())
                    .transSerial(cardTrans.getBizSerial())
                    .cardNo(cardTrans.getCardNo())
                    .cardType(cardTrans.getCardType())
                    .userName(cardTrans.getUserName())
                    .certificateNo(cardTrans.getCertificateNo())
                    .bankMobile(cardTrans.getBankMobile())
                    .systemNo(cardTrans.getSystemNo())
                    .createdAt(cardTrans.getCreatedAt())
                    .build());
            if (cardPutResp == null || StringUtils.isBlank(cardPutResp.getCardId())) {
                refreshSignCardContext.setHbCode(HBCode.BIND_CARD_RESP_ERROR.getCode());
                throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_RESP_ERROR);
            }
            cardIdByCardNoMap.put(cardTrans.getCardNo(),cardPutResp.getCardId());
        });
        refreshSignCardContext.setCardIdByCardNoMap(cardIdByCardNoMap);
        return createSuccessProcessResult();
    }
}
