package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.constant.ApplicationFeignName;
import cn.caijiajia.loancore.common.req.LendLoanQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanTagItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubLoanInfoQueryResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author zfl
 * @date 2025/4/2 17:17
 */
@FeignClient(
        value = ApplicationFeignName.APPLICATION_FEIGN_NAME,
        path = "/" + ApplicationFeignName.APPLICATION_FEIGN_NAME
)
public interface LoanQueryClient {

    /**
     * 对客放款成功借据查询
     *
     * @param req req
     * @return PaginationResp
     */
    @ApiOperation(value = "对客放款成功借据查询")
    @PostMapping(value = "/tnq/loanInfoQuery", produces = "application/json;charset=UTF-8")
    PaginationResp<CustomerLoanItem> loanInfoQuery(@Valid @RequestBody CustomerLoanInfoQueryReq req);

    /**
     * 对客放款成功子借据查询
     *
     * @param req req
     * @return PaginationResp
     */
    @ApiOperation(value = "对客放款成功子借据查询")
    @PostMapping(value = "/tnq/subLoanInfoQuery", produces = "application/json;charset=UTF-8")
    CustomerSubLoanInfoQueryResp subLoanInfoQuery(@Valid @RequestBody CustomerSubLoanInfoQueryReq req);

    /**
     * 对客出让记录查询
     *
     * @param req req
     * @return PaginationResp
     */
    @ApiOperation(value = "对客出让记录查询")
    @PostMapping(value = "/tnq/loanTagQuery", produces = "application/json;charset=UTF-8")
    PaginationResp<CustomerLoanTagItem> loanTagQuery(@Valid @RequestBody CustomerLoanTagQueryReq req);

    /**
     * 分页查询放款借据
     * @param req req
     * @return PaginationResp<LoanItem>
     */
    @ApiOperation(value = "分页查询放款借据")
    @PostMapping(value = "/tnq/lendLoanQuery", produces = "application/json;charset=UTF-8")
    PaginationResp<LoanItem> lendLoanQuery(@Valid @RequestBody LendLoanQueryReq req);
}
