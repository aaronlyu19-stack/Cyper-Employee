package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.constant.ApplicationFeignName;
import cn.caijiajia.loancore.common.req.fund.FundLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.fund.FundSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.fund.FundLoanItem;
import cn.caijiajia.loancore.common.resp.fund.FundSubLoanInfoQueryResp;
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
public interface FundQueryClient {
    /**
     * 对资放款成功借据查询
     *
     * @param req req
     * @return PaginationResp
     */
    @ApiOperation(value = "对资放款成功借据查询")
    @PostMapping(value = "/fund/loanInfoQuery", produces = "application/json;charset=UTF-8")
    PaginationResp<FundLoanItem> loanInfoQuery(@Valid @RequestBody FundLoanInfoQueryReq req);

    /**
     * 对资放款成功子借据查询
     *
     * @param req req
     * @return FundSubLoanInfoQueryResp
     */
    @ApiOperation(value = "对资放款成功子借据查询")
    @PostMapping(value = "/fund/subLoanInfoQuery", produces = "application/json;charset=UTF-8")
    FundSubLoanInfoQueryResp subLoanInfoQuery(@Valid @RequestBody FundSubLoanInfoQueryReq req);
}
