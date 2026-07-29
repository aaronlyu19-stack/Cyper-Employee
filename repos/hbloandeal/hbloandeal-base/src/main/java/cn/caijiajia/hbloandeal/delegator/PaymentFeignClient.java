package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbloandeal.bo.TransResult;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Created by roderickWang on 2/14/17.
 */
@FeignClient(name = "payment", path = "/payment")
public interface PaymentFeignClient {

    @GetMapping("/getAppPayParams")
    String getAppPayParam(
            @RequestParam("subject") String subject,
            @RequestParam("totalAmount") String totalAmount,
            @RequestParam("outTradeNo") String goodsOrderId,
            @RequestParam("passbackParams") String passbackParams,
            @RequestParam("thirdPayType") String thirdPayType,
            @RequestParam("body") String body,
            @RequestParam("clientIp") String clientIp,
            @RequestParam("bizCode") String bizCode,
            @RequestParam("bizSerial") String bizSerial,
            @RequestParam("transDetail") String transDetail,
            @RequestParam("tradeType") String tradeType,
            @RequestParam("openid") String openid
    );

    @PostMapping("/cardValidationNotException")
    ValidationResultResp cardValidationNotException(@RequestBody ValidationReq validationReq);

    @PostMapping("/queryIsValidationCard/{uid}")
    List<NeedValidationCardResp> needContractValidCard(@PathVariable("uid") String uid, @RequestBody List<NeedValidationCardReq> needValidationCardReqs);

    @GetMapping("/paymentMgr/channelSupportBankNameList")
    List<String> getChannelSupportBankNameList();

    @PutMapping(value = "/wechat/refund")
    TransResult weChatRefund(@RequestBody AppPayRefundReq form);


    @PostMapping("/queryChannelContractStatus")
    QueryChannelContractStatusResp queryChannelContractStatus(@RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq);


    /**
     * 用户支付－从用户卡中扣钱
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     */
    @PostMapping(value = "/userPay")
    PaymentResultResp userPay(@RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 异步扣款
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     */
    @PostMapping(value = "/asyncUserPay")
    PaymentResultResp asyncUserPay(@RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 商户支付－向用户卡中打钱
     * 使用：cn.caijiajia.payment.common.req.MerchPayReq
     */
    @PostMapping(value = "/merchPay")
    PaymentResultResp merchPay(@RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 询问是否有渠道能扣满足该笔扣款「无加密」
     */
    @PostMapping(value = "/preUserPayNoEncryption")
    Map<String, Object> preUserPayNoEncryption(@RequestBody UserPayReq req);

    /**
     * 询问是否有分账渠道能扣满足该笔扣款
     */
    @PostMapping(value = "/preLedgerUserPay")
    Boolean preLedgerUserPay(@RequestBody UserPayReq req);

    /**
     * 获取支付流水号
     */
    @GetMapping(value = "/queryChannelSerialNo")
    String queryChannelSerialNo(@RequestParam("channel") ThirdPartyChannel channel, @RequestParam(value = "bizType", defaultValue = "PAY") ThirdAppPayBizTypeEnum bizType);


    /**
     * 查询支付、放款结果
     */
    @GetMapping("/searchLog")
    PaymentResultResp getPaymentResult(@RequestParam Map<String, String> params);

    /**
     * 根据扣款流水号查询商户号
     */
    @GetMapping(value = "/merchId")
    Map<String, String> getMerchantIdByBizSerial(@RequestParam("bizSerial") String bizSerial);

    /**
     * 获取payment支持的支付渠道列表
     */
    @PostMapping(value = "/fetchPayChannels")
    FetchPayChannelResp fetchPayChannels(@RequestBody FetchPayChannelReq req);

    /**
     * 根据卡号获取用户的协议支付号列表
     *
     * @param cardNo 卡号
     */
    @GetMapping(value = "/card/{cardNo}/contractNo")
    List<PaymentContractNoResp> getContractNosByCardNo(@PathVariable("cardNo") String cardNo);

}
