package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.PayChannelBatchReq;
import cn.caijiajia.payment.common.resp.PayChannelResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface PayChannelConfigFeignClient {

    /**
     * 获取所有的已经启用的支付渠道列表信息
     * @return
     */
    @ApiOperation(value = "支付渠道列表查询")
    @GetMapping(value = "payChannel")
    List<PayChannelResp> getEnabledPayChannelList();

    /**
     * 全量更新支付渠道的名称和编码
     * @return
     */
    @ApiOperation(value = "更新支付渠道的名称和编码")
    @PutMapping(value = "payChannel")
    void putPayChannel(@RequestBody @Valid PayChannelBatchReq payChannelUpdateReq);

}
