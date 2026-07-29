package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.MgrLogReq;
import cn.caijiajia.payment.common.resp.CommonMgrConfResp;
import cn.caijiajia.payment.common.resp.MrgLogResp;
import cn.caijiajia.payment.common.resp.PageResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface CommonFeignClient {

    @ApiOperation(value = "获取payment中的配置信息和枚举信息")
    @GetMapping(value = "/common/config")
    CommonMgrConfResp getPaymentCommonConf();

    @ApiOperation(value = "获取支付管理哦诶值修改日志列表")
    @PostMapping(value = "/log/list")
    PageResp<MrgLogResp> getLogList(@RequestBody @Valid MgrLogReq logListReq);



    }
