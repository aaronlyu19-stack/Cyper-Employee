package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.CloseTradeRequest;
import cn.caijiajia.payment.common.req.FetchPayChannelReq;
import cn.caijiajia.payment.common.req.GetUserPayToolInfoReq;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.RefundReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.TransDetailReq;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.req.UserPayReq;
import cn.caijiajia.payment.common.resp.CloseTradeResponse;
import cn.caijiajia.payment.common.resp.FetchPayChannelResp;
import cn.caijiajia.payment.common.resp.GetUserPayToolInfoResp;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.TransDetailResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-08-09
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface PaymentFeignClient {

    /**
     * 用户支付－从用户卡中扣钱
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     * 加密方式的接口请求将下线，接口由 userPayV2 代替
     */
    @Deprecated
    @PostMapping(value = "/userPay")
    PaymentResultResp userPay(@Valid @RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 用户支付－从用户卡中扣钱
     */
    @PostMapping(value = "/userPayV2")
    UserPayResultResp userPayV2(@Valid @RequestBody UserPayFormReq userPayFormReq);


    /**
     * 获取代收工具信息
     *
     * 输出
     * @param getUserPayToolInfoReq
     * @return
     */
    @PostMapping(value = "/getUserPayToolInfo")
    GetUserPayToolInfoResp getUserPayToolInfo(@Valid @RequestBody GetUserPayToolInfoReq getUserPayToolInfoReq);

    /**
     * 异步扣款
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     * 加密方式的接口请求将下线，接口由 asyncUserPayV2 代替
     */
    @Deprecated
    @PostMapping(value = "/asyncUserPay")
    PaymentResultResp asyncUserPay(@Valid @RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 异步扣款
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     */
    @PostMapping(value = "/asyncUserPayV2")
    UserPayResultResp asyncUserPayV2(@Valid @RequestBody UserPayFormReq userPayFormReq);

    /**
     * 商户支付－向用户卡中打钱
     * 使用：cn.caijiajia.payment.common.req.MerchPayReq
     * 加密方式的接口请求将下线，接口由 merchPayV2 代替
     */
    @Deprecated
    @PostMapping(value = "/merchPay")
    PaymentResultResp merchPay(@Valid @RequestBody PaymentCipherReq paymentCipherReq);

    /**
     * 商户支付－向用户卡中打钱
     * 使用：cn.caijiajia.payment.common.req.MerchPayReq
     */
    @PostMapping(value = "/merchPayV2")
    MerchPayResultResp merchPayV2(@Valid @RequestBody MerchPayFormReq merchPayFormReq);

    /**
     * 询问是否有渠道能扣满足该笔扣款「无加密」
     */
    @PostMapping(value = "/preUserPayNoEncryption")
    Map<String, Object> preUserPayNoEncryption(@Valid @RequestBody UserPayReq req);

    /**
     * 询问是否有分账渠道能扣满足该笔扣款
     */
    @PostMapping(value = "/preLedgerUserPay")
    Boolean preLedgerUserPay(@Valid @RequestBody UserPayReq req);

    /**
     * 获取支付流水号
     */
    @GetMapping(value = "/queryChannelSerialNo")
    String queryChannelSerialNo(@RequestParam("channel") ThirdPartyChannel channel, @RequestParam(value = "bizType", defaultValue = "PAY") ThirdAppPayBizTypeEnum bizType);

    /**
     * 查询支付、放款结果
     * 后续使用 searchLogV2
     */
    @Deprecated
    @GetMapping(value = "/searchLog")
    PaymentResultResp getPaymentResult(@RequestParam("bizSerial") String bizSerial);

    /**
     * 查询支付、放款结果
     */
    @PostMapping(value = "/searchLogV2")
    TransLogResp searchLogV2(@RequestBody SearchLogForm searchLogForm);

    /**
     * 根据扣款流水号查询商户号
     */
    @GetMapping(value = "/merchId")
    Map<String, String> getMerchantIdByBizSerial(@RequestParam("bizSerial") String bizSerial);

    /**
     * 获取payment支持的支付渠道列表
     * @param req
     * @return
     */
    @PostMapping(value = "/fetchPayChannels")
    FetchPayChannelResp fetchPayChannels(@Valid @RequestBody FetchPayChannelReq req);
    
    /**
     * 根据卡号获取用户的协议支付号列表
     * @return
     */
    @GetMapping(value = "/card/{cardNo}/contractNo")
    List<PaymentContractNoResp> getContractNosByCardNo(@PathVariable("cardNo") String cardNo);

    /**
     * 关单接口
     *
     * @param closeTradeRequest
     * @return
     */
    @PostMapping(value = "/closeTrade")
    CloseTradeResponse closeTrade(@RequestBody @Valid CloseTradeRequest closeTradeRequest);

    /**
     * 不推荐使用此接口，获取交易结果详情请求
     * 适用场景：支付宝代扣，待支付时效不依赖此方式会下线
     *
     * @param transDetailReq
     * @return
     */
    @Deprecated
    @PostMapping("/getTransDetail")
    TransDetailResp getTransDetail(@RequestBody @Valid TransDetailReq transDetailReq);


    /**
     * 退款接口
     *
     * @param refundReq 退款请求
     * @return 退款结果
     */
    @ApiOperation(value = "退款接口")
    @PostMapping("/refund")
    MerchPayResultResp refund(@Valid @RequestBody RefundReq refundReq);

}
