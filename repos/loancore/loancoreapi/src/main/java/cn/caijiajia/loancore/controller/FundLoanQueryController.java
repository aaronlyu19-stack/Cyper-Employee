package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.fund.FundLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.fund.FundSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.fund.FundLoanItem;
import cn.caijiajia.loancore.common.resp.fund.FundSubLoanInfoQueryResp;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author zfl
 * @date 2025/3/21 16:47
 */
@Slf4j
@RestController
@Api(value = "对资借据")
@RequestMapping("/fund")
public class FundLoanQueryController {

    @Autowired
    private FundLoanQueryService fundLoanQueryService;

    /**
     * 对资放款成功借据查询
     *
     * @param req req
     * @return 对资放款成功借据查询响应
     */
    @ApiOperation(value = "对资放款成功借据查询")
    @PostMapping(value = "/loanInfoQuery", produces = "application/json;charset=UTF-8")
    public PaginationResp<FundLoanItem> loanInfoQuery(@Valid @RequestBody FundLoanInfoQueryReq req) {
        return fundLoanQueryService.loanInfoQuery(req);
    }

    /**
     * 对资放款成功子借据查询
     *
     * @param req req
     * @return 对资放款成功子借据查询响应
     */
    @ApiOperation(value = "对资放款成功子借据查询")
    @PostMapping(value = "/subLoanInfoQuery", produces = "application/json;charset=UTF-8")
    public FundSubLoanInfoQueryResp subLoanInfoQuery(@Valid @RequestBody FundSubLoanInfoQueryReq req) {
        return fundLoanQueryService.subLoanInfoQuery(req);
    }


}
