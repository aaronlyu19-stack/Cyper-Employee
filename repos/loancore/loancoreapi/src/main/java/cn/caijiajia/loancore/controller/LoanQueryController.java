package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.LendLoanQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.TnqLoanQueryResp;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanTagItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubLoanInfoQueryResp;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 客账查询接口
 * @author zfl
 * @date 2025/3/24 15:50
 */
@Api(value = "O系统查询")
@RestController
public class LoanQueryController {
    @Autowired
    private LoanQueryService loanQueryService;

    /**
     * 对客放款成功借据查询
     *
     * @param req req
     * @return PaginationResp<CustomerLoanItem>
     */
    @ApiOperation(value = "对客放款成功借据查询")
    @PostMapping(value = "/tnq/loanInfoQuery", produces = "application/json;charset=UTF-8")
    public PaginationResp<CustomerLoanItem> loanInfoQuery(@Valid @RequestBody CustomerLoanInfoQueryReq req) {
        return loanQueryService.loanInfoQuery(req);
    }

    /**
     * 对客放款成功子借据查询
     *
     * @param req req
     * @return CustomerSubLoanInfoQueryResp
     */
    @ApiOperation(value = "对客放款成功子借据查询")
    @PostMapping(value = "/tnq/subLoanInfoQuery", produces = "application/json;charset=UTF-8")
    public CustomerSubLoanInfoQueryResp subLoanInfoQuery(@Valid @RequestBody CustomerSubLoanInfoQueryReq req) {
        return loanQueryService.subLoanInfoQuery(req);
    }

    /**
     * 对客出让记录查询
     *
     * @param req req
     * @return PaginationResp<CustomerLoanTagItem>
     */
    @ApiOperation(value = "对客出让记录查询")
    @PostMapping(value = "/tnq/loanTagQuery", produces = "application/json;charset=UTF-8")
    public PaginationResp<CustomerLoanTagItem> loanTagQuery(@Valid @RequestBody CustomerLoanTagQueryReq req) {
        return loanQueryService.loanTagQuery(req);
    }


    /**
     * 分页查询放款借据
     * @param req req
     * @return PaginationResp<LoanItem>
     */
    @ApiOperation(value = "分页查询放款借据")
    @PostMapping(value = "/tnq/lendLoanQuery", produces = "application/json;charset=UTF-8")
    public PaginationResp<LoanItem> lendLoanQuery(@Valid @RequestBody LendLoanQueryReq req) {
        return loanQueryService.lendLoanQuery(req);
    }

}
