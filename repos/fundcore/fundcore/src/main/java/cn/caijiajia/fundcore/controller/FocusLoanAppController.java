package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 小贷多主体API类
 *
 * @author 黄士民
 * @date 2024/8/20 19:51
 */
@Slf4j
@RestController
@Api(tags = "小贷多主体API类")
public class FocusLoanAppController {

    @Autowired
    private FocusLoanService focusLoanService;


    @PostMapping("/credit")
    @ApiOperation("提审接口")
    public CreditResp submitCredit(@RequestBody @Valid CreditForm creditForm) {
        return focusLoanService.submitCredit(creditForm);
    }

    @GetMapping("/credit")
    @ApiOperation("授信结果查询接口")
    public CreditResp queryCredit(CreditQueryReq req) {
        return focusLoanService.queryCredit(req);
    }
}
