package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.resp.PostLoanAmountQueryResp;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;

@Slf4j
@RestController
@RequestMapping("/offlineRepayAmount")
public class PostLoanController {

    @Autowired
    private PostLoanService postLoanService;

    @ApiOperation("贷后金额查询")
    @RequestMapping(value = "/amountQuery", method = RequestMethod.GET)
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
    public PostLoanAmountQueryResp amountQuery(@Validated @NotBlank(message = "uid不能为空！") @RequestParam("uid") String uid) {
        return postLoanService.amountQuery(uid);
    }

}
