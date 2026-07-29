package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.CbsQueryRequest;
import cn.caijiajia.payment.common.resp.CbsQueryResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * CBS联行号查询Feign客户端
 *
 * @author CBS System
 * @date 2026-02-03
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface CbsFeignClient {

    /**
     * 查询联行号数据
     *
     * @param request 查询请求
     * @return 查询响应
     */
    @ApiOperation(value = "查询联行号数据")
    @PostMapping(value = "/api/cbs/cnaps/query")
    CbsQueryResponse query(@Valid @RequestBody CbsQueryRequest request);
}
