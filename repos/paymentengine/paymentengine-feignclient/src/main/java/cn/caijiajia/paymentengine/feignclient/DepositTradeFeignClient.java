package cn.caijiajia.paymentengine.feignclient;


import cn.caijiajia.paymentengine.common.request.DepositReq;
import cn.caijiajia.paymentengine.common.request.DepositResultReq;
import cn.caijiajia.paymentengine.common.response.DepositResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

@FeignClient(name = "paymentengine", path = "/paymentengine")
public interface DepositTradeFeignClient {
    /**
     * 打款接口
     *
     * @param depositReq
     * @return
     */
    @RequestMapping(value = "/deposit/submit", method = RequestMethod.POST)
    DepositResp submitDeposit(@Valid @RequestBody DepositReq depositReq);

    /**
     * 打款结果查询接口
     *
     * @param resultReq
     * @return
     */
    @RequestMapping(value = "/deposit/result", method = RequestMethod.POST)
    DepositResp depositResult(@Valid @RequestBody DepositResultReq resultReq);
}
