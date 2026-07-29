package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.BanlanceWithDrawReq;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.common.response.BanlanceWithDrawResp;
import cn.caijiajia.paymentengine.common.response.QueryPayTransLogResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/10 19:54
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/banlance")
public interface BanlanceFeignClient {

    @ApiOperation("溢缴款提现")
    @PostMapping("/withDraw")
    BanlanceWithDrawResp banlanceWithDraw(@Valid @RequestBody BanlanceWithDrawReq banlanceWithDrawReq);


    @ApiOperation("溢缴款提现结果查询")
    @GetMapping("/withDrawResult/{bizSerial}")
    BanlanceWithDrawResp banlanceWithDrawResult(@PathVariable(value = "bizSerial") String bizSerial);

    /**
     * 分页获取交易记录
     * @param req 请求对象
     * @return 记录
     */
    @ApiOperation("分页获取交易记录")
    @RequestMapping(value = "/queryPayTransLog", method = RequestMethod.POST)
    QueryPayTransLogResp queryPayTransLog(@Valid @RequestBody QueryPayTransLogReq req);
}
