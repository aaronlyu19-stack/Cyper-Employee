package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.component.service.LendService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 资金账借款相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "资金账借款")
@RestController
public class FundLendController {

    @Autowired
    private LendService lendService;

    /**
     * 资金借款入账
     *
     * @param req req
     * @return LendIncomeResp
     */
    @ApiOperation(value = "资金借款入账")
    @PostMapping(value = "/fund/lend/income", produces = "application/json;charset=UTF-8")
    public LendIncomeResp fundLendIncome(@Valid @RequestBody FundLendIncomeReq req) {
        return lendService.fundLendIncome(req);
    }
}
