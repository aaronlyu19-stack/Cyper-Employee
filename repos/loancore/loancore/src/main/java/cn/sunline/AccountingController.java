package cn.sunline;

import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyResp;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账务相关接口控制器
 *
 * @author wangtaotao
 */
@Api(value = "账务相关接口控制器")
@RestController
@RequestMapping("/accounting")
public class AccountingController extends ControllerHandler {

    /**
     * 账务申请锁单
     */
    private final static String ACCOUNTING_APPLY = "tfbAccountingApply";
    /**
     * 账务申请解锁
     */
    private final static String ACCOUNTING_CANCEL = "tfbAccountingCancel";

    /**
     * 1.参数校验：订单非终态、无在途锁定、非出让和预出让
     * 2.新增一条cls_order记录，order_type = 'ACCOUNTING'，order_status = 'J'，orig_order_id 为上游传参，例如贷后减免流水号
     * 3.账务申请锁定成功后，其他业务场景增加账务在途校验，包括资产打标、协商还款、线下预约还款、退货、调账、退款、还款冲销、还款锁单
     * 4.账务申请锁定成功后，对订单停息停费
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "账务申请锁单")
    @PostMapping(value = "/apply", produces = "application/json;charset=UTF-8")
    public AccountingApplyResp apply(@RequestBody AccountingApplyReq req) {
        return super.handler(ACCOUNTING_APPLY, req, AccountingApplyResp.class);
    }

    /**
     * 1.更新与orig_order_id对应记录的cls_order表order_status = ’S‘
     * 2.账务申请解锁成功后，其他业务场景可正常处理，包括资产打标、协商还款、线下预约还款、退货、调账、退款、还款冲销、还款锁单
     * 3.账务申请解锁成功后，订单开始出息出费
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "账务申请解锁")
    @PostMapping(value = "/cancel", produces = "application/json;charset=UTF-8")
    public AccountingCancelResp cancel(@RequestBody AccountingCancelReq req) {
        return super.handler(ACCOUNTING_CANCEL, req, AccountingCancelResp.class);
    }

}
