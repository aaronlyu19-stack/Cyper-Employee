package cn.sunline;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.PackageRepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;


/**
 * 还款入账
 *
 * @author wangtaotao
 */
@Api(value = "还款入账")
@RestController
public class RepayController {

    private final static String TfcRepay = "tfcRepay";
    /**
     * 还款入账V2
     */
    private final static String REPAY_INCOME = "repayIncome";
    /**
     * 打包还款入账
     */
    private final static String PACKAGE_REPAY_INCOME = "packageRepayIncome";

    @Autowired
    private ControllerHandler controllerHandler;

    @ApiOperation(value = "还款入账")
    @PostMapping(value = "/tfcRepay", produces = "application/json;charset=UTF-8")
    @FlowNode(nodeId = FlowNodeConstants.EXECUTE_REPAY_INCOME,contextSourceType= ContextSourceType.METHOD_PARAM)
    public RepayIncomeResp TfcRepay(@FlowNodeBizData(type = ContextBizDataType.PROXY) @RequestBody RepayIncomeReq req) {
        return controllerHandler.handler(TfcRepay, req, RepayIncomeResp.class);
    }

    @ApiOperation(value = "还款入账V2")
    @PostMapping(value = "/repay/income", produces = "application/json;charset=UTF-8")
    @FlowNode(nodeId = FlowNodeConstants.EXECUTE_REPAY_INCOME,contextSourceType= ContextSourceType.METHOD_PARAM)
    public RepayIncomeV2Resp repayIncome(@FlowNodeBizData(type = ContextBizDataType.PROXY)@RequestBody RepayIncomeV2Req req) {

        return controllerHandler.handler(REPAY_INCOME, req, RepayIncomeV2Resp.class);
    }

    @ApiOperation(value = "打包还款入账")
    @PostMapping(value = "/package/repay/income", produces = "application/json;charset=UTF-8")
    @FlowNode(nodeId = FlowNodeConstants.EXECUTE_REPAY_INCOME,contextSourceType= ContextSourceType.METHOD_PARAM)
    public RepayIncomeV2Resp packageRepayIncome(@FlowNodeBizData(type = ContextBizDataType.PROXY)@RequestBody PackageRepayIncomeReq req) {
        return controllerHandler.handler(PACKAGE_REPAY_INCOME, req, RepayIncomeV2Resp.class);
    }

}
