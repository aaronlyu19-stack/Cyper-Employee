package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-08-12
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface ValidationFeignClient {

    /**
     * 普通验卡，不抛出异常
     */
    @PostMapping(value = "/cardValidationNotException")
    ValidationResultResp cardValidationNotException(@Valid @RequestBody ValidationReq req);

    /**
     * 查询是否需要进行协议验卡
     */
    @PostMapping(value = "/queryIsValidationCard/{uid}")
    List<NeedValidationCardResp> needContractValidCard(@PathVariable("uid") String uid, @Valid @RequestBody List<NeedValidationCardReq> needValidationCardReqs);

    /**
     * 协议支付预绑卡
     */
    @PostMapping(value = "/v2/preValidationCard")
    ContractValidationResp preValidationCardV2(@Valid @RequestBody PreValidationCardReq preValidationReq);

    /**
     * 协议支付确认绑卡
     */
    @PostMapping(value = "/doValidationCard")
    ContractValidationResp doValidationCard(@Valid @RequestBody DoValidationCardReq doValidationReq);

    /**
     * 更新绑卡信息
     * @param refreshValidationReq 请求对象
     * @return 响应
     */
    @PostMapping(value = "/refreshValidationTrans")
    RefreshValidationResp refreshValidationTrans(@Valid @RequestBody RefreshValidationReq refreshValidationReq);

    /**
     * 支付公司名称、签约状态
     */
    @PostMapping(value = "/queryChannelContractStatus")
    QueryChannelContractStatusResp queryChannelContractStatus(@Valid @RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq);

    /**
     * 批量保存从其他资方共享过来的协议签约记录
     */
    @PostMapping(value = "/batchSaveShareSignContract")
    ShareSignContractResponse batchSaveShareSignContract(@Valid @RequestBody ShareSignContractReq shareSignContractReq);

    /**
     * 查询绑卡支持的银行列表
     * @param bindCardSupportBankListReq 查询银行卡列表的申请参数
     * @return 支持的银行卡列表
     */
    @PostMapping("/card/bind/getSupportBankList")
    BindCardSupportBankListResp getSupportBankList(@Valid @RequestBody BindCardSupportBankListReq bindCardSupportBankListReq);

    /**
     * 获取绑卡申请参数
     * @param bindCardParamsReq 绑卡交易参数获取请求
     * @return 绑卡交易参数返回
     */
    @PostMapping("/card/bind/getAppSignParams")
    BindCardParamsResp getAppSignParams(@Valid @RequestBody BindCardParamsReq bindCardParamsReq);

    /**
     * 查询用户签约信息
     *
     * @param queryChannelContractStatusReq
     * @return
     */
    @PostMapping("/querySignContractInfo")
    ChannelContractInfoResp querySignContractInfo(@RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq);

}
