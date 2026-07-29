package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.cardengine.common.msg.DefaultCardUpdatedMsg;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.fundcore.bo.common.UpadateRepayCardBo;
import cn.caijiajia.fundcore.bo.common.UpdateRepayCardResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.fundcore.common.CardFCService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @Description 百信获取用户默认还款卡信息
 * @Author zhuangyusong
 * @Date 2020/2/13 8:34 下午
 **/

@Slf4j
@Service
public class AibankRepayCardService {

    @Autowired
    private CardFCService cardFCService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Autowired
    private Configs configs;

    // 获取默认还款卡信息
    public JSONObject getRepayCardInfo(LendForm lendForm) {
        JSONObject jsonObject = new JSONObject();
        if (null != lendForm && StringUtils.isNotBlank(lendForm.getStageOrderNo())) {
            if (!FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.GET_REPAY_CARD_BY_CARDENGINE_SWITCH, lendForm.getUid(), configs.getFunGrayConfig())) {
                DefaultDebitCardResp defaultDebitCardResp = cardFCService.defaultRepayCardInfo(lendForm.getStageOrderNo(), null, null);
                if (null != defaultDebitCardResp && null != defaultDebitCardResp.getCardNo()) {
                    jsonObject.put("repayCardInfo", defaultDebitCardResp.getCardNo());
                }
            } else {
                jsonObject.put("repayCardInfo", Optional.ofNullable(lendForm.getDebitCardNo()).orElse(lendForm.getCreditCardNo()));
            }
            return jsonObject;
        }
        log.warn("百信获取还款卡信息传参异常");
        return jsonObject;
    }

    // 获取用户更新后的还款卡信息并且推送给资方
    public UpdateRepayCardResult pushRepayCardUpdInfoToAibank(DefaultCardUpdatedMsg e) {
        UpdateRepayCardResult result = new UpdateRepayCardResult();
        if (null != e) {
            // 通过uid去aibankfund.stage_order表中查询是否存在成功的在途借款订单 如果存在多笔订单，则多次调用该接口，推送消息给百信
            List<StageOrder> stageOrders = stageOrderService.queryStageOrderByUidAndStatus(e.getUid());
            log.info("通过uid:{},查询stage_order表符合条件的借款订单数:{}", e.getUid(), stageOrders.size());
            if (stageOrders.size() >= 1) {
                for (StageOrder order : stageOrders) {
                    // 通过网关调用:更新还款卡信息接口
                    String reqStr = JSONObject.toJSONString(buildUpdateReapyCardReqParm(order, getUpdateRepayCardInfo(e)));
                    result = fundGatewayAdaptor.sendMsg("AIBANK", TransCodeEnum.UPDATE_REPAY_CARD, reqStr, UpdateRepayCardResult.class);
                }
                if (null != result) {
                    return JSONObject.parseObject(JSONObject.toJSONString(result), UpdateRepayCardResult.class);
                }
            } else {
                log.info("用户:{}在百信没有借款成功的订单记录", e.getUid());
                return result;
            }
        }

        return null;
    }

    /**
     * 调card系统的/card/cards/{cardId}获取更新后的还款卡账户信息
     *
     * @param e cardengine发送过来的消息体
     * @return
     */
    public CustomerCardInfoBo getUpdateRepayCardInfo(DefaultCardUpdatedMsg e) {
        if (null != e) {
            return fundCoreCustomerCardService.getCardByCardId(e.getUid(), e.getCardId());
        }
        return new CustomerCardInfoBo();
    }


    /**
     * 构建百信还款卡信息更新接口请求参数
     *
     * @param stageOrder 符合条件的订单信息
     * @param card       更新的后的还款卡账户信息
     * @return
     */
    public UpadateRepayCardBo buildUpdateReapyCardReqParm(StageOrder stageOrder, CustomerCardInfoBo card) {
        // 随机生成外部订单号 标识唯一一笔业务
        String outerOrderId = sequenceUtil.getSeqNo(BankEnum.AIBANK.name(), BizSupportEnum.REPAY);
        log.info("生成的外部订单号outerOrderId是:{}", outerOrderId);
        UpadateRepayCardBo repayCardBo = new UpadateRepayCardBo();
        if (null != stageOrder && null != card) {
            repayCardBo = UpadateRepayCardBo.builder()
                    .accountName(card.getUname())
                    .accountPhone(card.getMobile())
                    .accountNo(card.getCardNo())
                    .certNo(card.getCertificateNo())
                    .outerLoanId(stageOrder.getStageOrderNo()) // 合作方借据号 数禾这边的订单号
                    .outerOrderId(outerOrderId).build();
            return repayCardBo;
        }
        return repayCardBo;
    }
}
