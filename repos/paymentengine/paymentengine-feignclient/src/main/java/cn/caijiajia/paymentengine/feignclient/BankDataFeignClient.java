package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/10 14:28
 **/

@FeignClient(name = "paymentengine", path = "/paymentengine/bank")
public interface BankDataFeignClient {

    @ApiOperation("支持的银行卡列表查询接口")
    @RequestMapping(value = "/getBankList", method = RequestMethod.POST)
    List<BankInfoQueryResp> getBankList(@RequestBody BankInfoQueryReq request);
}
