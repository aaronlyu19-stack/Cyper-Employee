package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.resp.ContractValidationResp;
import cn.caijiajia.payment.common.resp.RefreshValidationResp;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 调用支付系统更新数据
 *
 * @author: wuqingwu
 * @create: 2025/04/11 13:58
 */
@Slf4j
@Process(BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700030)
public class RefreshSignCardP700030ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private ICardTransService cardTransService;


    @Override
    public String getName() {
        return BizFlowConstants.REFRESH_SIGN_CARD_NODE_P700030;
    }

    @Override
    public ProcessResult process(RefreshSignCardContext refreshSignCardContext) {
        RefreshSignCardReq refreshSignCardReq = refreshSignCardContext.getRefreshSignCardReq();
        //获取所有交易记录
        List<CardTrans> cardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        List<String> outOrderNoList = cardTransList.stream().filter(item -> StringUtils.isNotBlank(item.getOuterOrderNo())).map(CardTrans::getOuterOrderNo).distinct().collect(Collectors.toList());
        //更新支付信息
        RefreshValidationResp refreshValidationResp = paymentValidationClient.refreshTrans(refreshSignCardReq.getUid(), outOrderNoList);
        if(refreshValidationResp == null || refreshValidationResp.getStatus() == null){
            return createPausedProcessResult("payment更新返回失败");
        }
        if(ValidationResultStatus.SUCCESS.name().equals(refreshValidationResp.getStatus())){
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(refreshValidationResp.getMessage());
    }
}
