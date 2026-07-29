package cn.caijiajia.fundcore.service.confirm;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.fundcore.bo.confirm.ConfirmPageGwResp;
import cn.caijiajia.bankgateway.common.req.ConfirmPageInfoReq;
import cn.caijiajia.bankgateway.common.resp.ConfirmPageInfoResp;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 确认页信息查询服务
 * <p>
 * 调用资金网关（fundgw）获取资方H5确认页地址，供用户在中信消金确认页完成借款确认。
 * 主流程：查询借款卡信息 → 组装参数调用资金网关 → 返回确认页URL
 */
@Slf4j
@Service
public class ConfirmPageInfoService {

    private static final String PAGE_SCENE_LOAN = "loan";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    /**
     * 查询资方确认页信息
     * <p>
     * 完整流程：
     * 1. 根据cardId通过CustomerCardFeignClientProxy查询借款银行卡信息（卡号、联行号）
     * 2. 将订单号作为applSeq，连同借款参数、银行卡信息组装后调用资金网关
     * 3. 从网关响应中提取确认页URL返回给调用方
     *
     * @param req 确认页查询请求，包含orderNo、loanLifeToken、assetBank、借款金额/期数/利率、卡ID、回调地址
     * @return 成功时返回包含redirectUrl的响应，失败时返回fail响应
     */
    public ConfirmPageInfoResp queryConfirmPageInfo(ConfirmPageInfoReq req) {

        // 第一步：通过feign client直接查询借款卡信息，获取卡号和联行号
        CardVo cardVo = queryCardInfo(req);
        if (cardVo == null) {
            return ConfirmPageInfoResp.fail();
        }

        // 第二步：组装参数调用资金网关，orderNo直接作为applSeq传给资方
        ConfirmPageGwResp gwResp = callFundGateway(req, cardVo);
        if (gwResp == null || gwResp.getStatus() != StatusEnum.SUCCESS) {
            return ConfirmPageInfoResp.fail();
        }


        // 第三步：提取确认页URL
        String redirectUrl = gwResp.getUrl();
        if (redirectUrl == null || redirectUrl.isEmpty()) {
            return ConfirmPageInfoResp.fail();
        }

        return ConfirmPageInfoResp.success(redirectUrl);
    }

    /**
     * 查询借款银行卡信息
     * <p>
     * 通过CustomerCardFeignClientProxy直接调用客户中心feign接口，
     * 根据cardId查询银行卡详情，获取卡号（cardNo）和联行号（cardName），用于组装网关请求参数。
     *
     * @param req 请求参数，取uid和lendCardId
     * @return 银行卡信息，查询异常或无结果时返回null
     */
    private CardVo queryCardInfo(ConfirmPageInfoReq req) {
        try {
            CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardId(req.getUid(), req.getLendCardId());
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                log.warn("queryConfirmPageInfo: 未查询到银行卡信息, uid={}, lendCardId={}", req.getUid(), req.getLendCardId());
                return null;
            }
            return cardWrapper.getCard();
        } catch (Exception e) {
            log.error("queryConfirmPageInfo: 查询银行卡信息异常, uid={}, lendCardId={}",
                    req.getUid(), req.getLendCardId(), e);
            return null;
        }
    }

    /**
     * 组装网关请求参数并调用资金网关
     * <p>
     * 将以下参数平铺组装为JSON请求体，通过FundGatewayAdaptor发送给资金网关：
     * - 订单信息：orderNo（订单流水号，同时作为applSeq传给资方）
     * - 场景标识：pageScene 固定为 "loan"
     * - 借款参数：lendAmt（金额/元）、stage（期数/月）、annualFeeRate（年化利率）
     * - 银行卡信息：cardNo（收款卡号）、cardName（联行号）
     * - 回调地址：callbackUrl
     *
     * @param req    确认页查询请求
     * @param cardVo 借款银行卡信息
     * @return 资金网关响应，调用异常时返回null
     */
    private ConfirmPageGwResp callFundGateway(ConfirmPageInfoReq req, CardVo cardVo) {
        // 组装业务参数，orderNo直接作为applSeq传给资方
        JSONObject body = new JSONObject();
        body.put("orderNo", req.getOrderNo());
        body.put("applSeq", req.getOrderNo());
        body.put("pageScene", PAGE_SCENE_LOAN);
        body.put("callbackUrl", req.getCallbackUrl());
        body.put("lendAmt", req.getLendAmt());
        body.put("stage", req.getStage());
        body.put("annualFeeRate", req.getAnnualFeeRate().toPlainString());
        body.put("cardNo", cardVo.getCardNo());
        body.put("cardName", cardVo.getCardName());
        // 发送请求
        try {
            return fundGatewayAdaptor.sendMsg(
                    req.getBank(), TransCodeEnum.CONFIRM_PAGE_QUERY,
                    body.toJSONString(), ConfirmPageGwResp.class);
        } catch (Exception e) {
            log.error("queryConfirmPageInfo: fundgw调用异常, orderNo={}", req.getOrderNo(), e);
            return null;
        }
    }
}
