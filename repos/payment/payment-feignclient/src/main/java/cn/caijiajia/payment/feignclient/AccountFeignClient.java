package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.account.GetAccountBalanceReq;
import cn.caijiajia.payment.common.req.account.GetAccountElectronicBillInfoReq;
import cn.caijiajia.payment.common.req.account.GetAccountElectronicBillInnerPathInfoReq;
import cn.caijiajia.payment.common.req.account.GetAccountTransInfoDetailReq;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoReq;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoResp;
import cn.caijiajia.payment.common.req.account.QueryPayChannelAccountInfoReq;
import cn.caijiajia.payment.common.req.account.QueryPayChannelAccountInfoResp;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoReq;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoResp;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceReq;
import cn.caijiajia.payment.common.req.account.SyncAccountTransInfoReq;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.common.resp.account.AccountBalanceInfoResp;
import cn.caijiajia.payment.common.resp.account.AccountElectronicBillInfoResp;
import cn.caijiajia.payment.common.resp.account.AccountTransInfoResp;
import cn.caijiajia.payment.common.resp.account.ElectronicBillInnerPathInfoResp;
import cn.caijiajia.payment.common.resp.base.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2019-08-12
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface AccountFeignClient {

    @PostMapping("/getCmbcPayTransInfo")
    GetCmbcTransInfoResp getCmbcPayTransInfo(@Valid @RequestBody GetCmbcTransInfoReq getCmbcTransInfoReq);

    @PostMapping("/listPayChannelAccountInfo")
    QueryPayChannelAccountInfoResp listPayChannelAccountInfo(@Valid @RequestBody QueryPayChannelAccountInfoReq queryPayChannelAccountInfoReq);

    @PostMapping("/account/getTransInfoDetail")
    CommonResp<AccountTransInfoResp> getTransInfoDetail(@RequestBody @Valid GetAccountTransInfoDetailReq getTransInfoDetailReq);

    @PostMapping("/account/getElectronicBillInfo")
    CommonResp<AccountElectronicBillInfoResp> getElectronicBillInfo(@RequestBody @Valid GetAccountElectronicBillInfoReq getAccountElectronicBillInfoReq);

    /**
     * 获取电子回单内部存储路径信息
     *
     * @param req 请求参数
     *
     * @return 电子回单信息
     */
    @PostMapping("/account/getElectronicBillInnerPathInfo")
    CommonResp<ElectronicBillInnerPathInfoResp> getElectronicBillInnerPathInfo(@RequestBody @Valid GetAccountElectronicBillInnerPathInfoReq req);

    @PostMapping("/account/getBalance")
    CommonResp<AccountBalanceInfoResp> getBalance(@RequestBody @Valid GetAccountBalanceReq getAccountBalanceReq);

    /**
     * 同步账户余额（保存）
     *
     * @param req 请求参数
     * @return 请求结果
     */
    @PostMapping("/account/syncAccountBalance")
    CommonResp<String> syncAccountBalance(@RequestBody @Valid SyncAccountBalanceReq req);

    /**
     * 同步清分账户余额
     * 1.从清分渠道查询账户余额
     * 2.更新账户余额
     * 3.返回账户余额信息
     *
     * @param syncAccountBalanceInfoReq 请求对象
     * @return 账户余额信息
     */
    @PostMapping("/account/syncClAccountBalanceInfo")
    ResponseData<SyncAccountBalanceInfoResp> syncClAccountBalanceInfo(@Valid @RequestBody SyncAccountBalanceInfoReq syncAccountBalanceInfoReq);

    /**
     * 同步账户交易明细（保存）
     *
     * @param req 请求参数
     * @return 请求结果
     */
    @PostMapping("/account/syncAccountTransInfo")
    CommonResp<String> syncAccountTransInfo(@RequestBody @Valid SyncAccountTransInfoReq req);

}