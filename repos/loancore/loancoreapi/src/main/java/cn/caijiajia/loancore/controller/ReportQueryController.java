package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.LoanReportQueryReq;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LoanReportResp;
import cn.caijiajia.loancore.component.service.query.ReportQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * O系统查询上报订单
 * @author zfl
 * @date 2025/4/14 15:01
 */
@Api(value = "O系统查询上报订单")
@RestController
public class ReportQueryController {
    @Autowired
    private ReportQueryService reportQueryService;

    /**
     * 上报借据号查询
     *
     * @param req req
     * @return LoanReportResp
     */
    @ApiOperation(value = "上报借据号查询")
    @PostMapping(value = "/tnq/queryReportOrder", produces = "application/json;charset=UTF-8")
    public LoanReportResp queryReportOrder(@Valid @RequestBody LoanReportQueryReq req) {
        LoanReportResp resp = new LoanReportResp();
        List<String> orderNos = reportQueryService.queryReportOrder(req.getUid(), req.getBillNos());
        resp.setUid(req.getUid());
        resp.setBillNos(orderNos);
        return BaseResp.newSuccessResp(resp);
    }
}
