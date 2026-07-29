package cn.caijiajia.channelcore.feignclient;

import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = ChannelQuerGuaranteePlansFeignClient.ZHX_SERVICE_NAME, path = ChannelQuerGuaranteePlansFeignClient.ZHX_ROOT_URL)
public interface ChannelQuerGuaranteePlansFeignClient {
    // 服务名称
    String ZHX_SERVICE_NAME = "${feign.channelcore.name:zhxchannelcore}";
    // 根路径
    String ZHX_ROOT_URL = "/" + ZHX_SERVICE_NAME;
    @PostMapping("/guarantee/repay/getGuaranteePlans")
    GetGuaranteePlansResponse getGuaranteePlans(@RequestBody GetGuaranteePlansRequest request);

    /**
     * 渠道代扣提交（用户维度）
     *
     * @param guaranteeDeductSubmitRequest 渠道代扣提交请求
     * @return 渠道代扣提交结果
     */
    @PostMapping(value = "/guarantee/deduct/submit")
    GuaranteeDeductSubmitResponse guaranteeDeductSubmit(@RequestBody GuaranteeDeductSubmitRequest guaranteeDeductSubmitRequest);

    /**
     * 渠道待还查询
     *
     * @param unpaidQueryRequest 渠道待还查询请求
     * @return 渠道待还查询结果
     */
    @PostMapping(value = "/guarantee/unpaid/query")
    GuaranteeUnpaidQueryResponse guaranteeUnpaidQuery(@RequestBody GuaranteeUnpaidQueryRequest unpaidQueryRequest);

    /**
     * 渠道代扣申请
     *
     * @param guaranteeDeductApplyRequest 渠道代扣申请请求
     * @return 渠道代扣申请结果
     */
    @PostMapping(value = "/guarantee/deduct/apply")
    GuaranteeDeductApplyResponse guaranteeDeductApply(@RequestBody GuaranteeDeductApplyRequest guaranteeDeductApplyRequest);

    /**
     * 渠道代扣查询
     *
     * @param guaranteeDeductQueryRequest 渠道代扣查询请求
     * @return 渠道代扣结果
     */
    @PostMapping(value = "/guarantee/deduct/query")
    GuaranteeDeductQueryResponse guaranteeDeductQuery(@RequestBody GuaranteeDeductQueryRequest guaranteeDeductQueryRequest);

}
