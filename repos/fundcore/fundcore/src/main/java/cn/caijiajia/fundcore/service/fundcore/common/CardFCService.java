package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.cardengine.FeignCardService;
import cn.caijiajia.fundcore.feign.cardengine.req.DefaultDebitCardReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.tradecommon.tradebase.enums.RequestSourceCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * fundcore包装的卡服务
 *
 * @author GengZhuozhuo
 * @date 2019-11-13
 */
@Slf4j
@Service
public class CardFCService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FeignCardService feignCardService;

    /**
     * 获取用户默认还款卡
     *  不适用场景：还款时，资方从用户账户中扣款
     * @param stageOrderNo
     * @param bankName     若为null，则取Stage_order.fund
     * @param product      若为null，则取Stage_order.fund
     * @return
     */
    public DefaultDebitCardResp defaultRepayCardInfo(String stageOrderNo, String bankName, String product) {
        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        DefaultDebitCardReq debitCardReq = DefaultDebitCardReq.builder()
                .systemNo(SystemNoCode.HB)
                .bizType(BizTypeCode.valueOf(order.getBizType()))
                .assetBank(BankEnum.valueOf(order.getFund()))
                .assetProductId(order.getFund())
                .uid(order.getUid())
                .requestSource(RequestSourceCode.APP.name())
                .build();

        if (StringUtils.isNotBlank(bankName)) {
            debitCardReq.setAssetBank(BankEnum.valueOf(order.getFund()));
        }

        if (StringUtils.isNotBlank(product)) {
            debitCardReq.setAssetProductId(order.getFund());
        }

        return feignCardService.fetchDefaultDebitCard(debitCardReq);
    }

}
