package cn.caijiajia.repayengineapi.controller;

import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import cn.caijiajia.repayengineapi.api.RepayTrialApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 还款试算
 * @description: 还款试算
 * @author: wuqingwu
 * @create: 2024/09/09 10:17
 */
@Slf4j
@RestController
@RequestMapping("/trial")
@Api("还款试算相关操作")
public class RepayTrialApiController {

    @Autowired
    private RepayTrialApiService repayTrialApiService;

    /**
     * 还款试算
     * @param repayTrialApiReq 请求对象
     * @return 响应对象
     */
    @ApiOperation("还款试算提交")
    @PostMapping(value = "/repayTrial")
    public RepayTrialApiResp repayTrial(@Valid @RequestBody RepayTrialApiReq repayTrialApiReq) {
        return repayTrialApiService.repayTrial(repayTrialApiReq);
    }
}
