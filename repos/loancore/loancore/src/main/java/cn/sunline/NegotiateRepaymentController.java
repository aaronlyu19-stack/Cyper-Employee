package cn.sunline;

import cn.sunline.cls.own.service.api.tfm.proto.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 14:24
 */
@Api(value="协商还款")
@RestController
@RequestMapping(value="/negotiateRepayment")
public class NegotiateRepaymentController {

    @Autowired
    private ControllerHandler controllerHandler;

    private final static String negotiateRepaymentApply = "negotiateRepaymentApply";

    private final static String negotiateRepaymentConfirm = "negotiateRepaymentConfirm";

    private final static String negotiateRepaymentCancel = "negotiateRepaymentCancel";

    private final static String negotiateRepaymentQueryRecord = "negotiateRepaymentQueryRecord";

    @ApiOperation(value="协商还款申请")
    @PostMapping(value = "/apply", produces = "application/json;charset=UTF-8")
    public NegotiateRepaymentResp apply(@RequestBody NegotiateRepaymentApplyReq req) {
        return controllerHandler.handler(negotiateRepaymentApply, req, NegotiateRepaymentResp.class);
    }

    @ApiOperation(value="协商还款确认")
    @PostMapping(value = "/confirm", produces = "application/json;charset=UTF-8")
    public NegotiateRepaymentResp confirm(@RequestBody NegotiateRepaymentConfirmReq req) {
        return controllerHandler.handler(negotiateRepaymentConfirm, req, NegotiateRepaymentResp.class);
    }

    @ApiOperation(value="协商还款取消")
    @PostMapping(value = "/cancel", produces = "application/json;charset=UTF-8")
    public NegotiateRepaymentResp cancel(@RequestBody NegotiateRepaymentCancelReq req) {
        return controllerHandler.handler(negotiateRepaymentCancel, req, NegotiateRepaymentResp.class);
    }


    @ApiOperation(value="协商还款记录查询")
    @PostMapping(value = "/query/record", produces = "application/json;charset=UTF-8")
    public NegotiateRepaymentQueryResp queryRecord(@RequestBody NegotiateRepaymentQueryReq req) {
        return controllerHandler.handler(negotiateRepaymentQueryRecord, req, NegotiateRepaymentQueryResp.class);
    }


}
