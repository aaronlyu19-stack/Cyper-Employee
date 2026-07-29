package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.preloan.PreLoanInfoResp;
import cn.caijiajia.lendengine.service.open.OpenTradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/openapi")
@Slf4j
@Api(tags = {"开放提供服务"})
public class OpenApiController {

    @Autowired
    private OpenTradeService openTradeService;

    @ApiOperation("获取预借款用户状态")
    @RequestMapping(value = "/getPreLoanInfo/{uid}", method = RequestMethod.GET)
    public PreLoanInfoResp queryPreLoanInfo(@PathVariable String uid) {
        return openTradeService.queryPreLoanInfo(uid);
    }
}
