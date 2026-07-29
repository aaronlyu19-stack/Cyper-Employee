package cn.caijiajia.repayengine.controller;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReqV3;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.IRepayApplyBizFlowService;
import cn.caijiajia.repayengine.service.repay.repaytrial.IRepayTrialService;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**
 * 还款试算
 */
@RestController
@Api(value = "还款试算")
public class RepayTrialController {

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private IRepayTrialService repayTrialService;

    @Autowired
    private IRepayApplyBizFlowService repayApplyBizFlowService;

    @Autowired
    private IGrayRouteService grayRouteService;

    @ApiOperation("还款试算")
    @RequestMapping(value = "/repay_trial", method = RequestMethod.POST)
    @Deprecated
    public RepayTrialCalculationResp repayTrialCalculation(@Valid @RequestBody RepayTrialCalculationReq req) {
        return repayTrialService.repayTrial(req);
    }


    @ApiOperation("还款试算-v2.0.0")
    @RequestMapping(value = "/repay_trial/v2.0.0", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public RepayTrialResp repayTrial(@Valid @RequestBody RepayTrialReq req) {
        preCheck(req);
        //分期制：判断订单中是否包含小贷+担保订单，如果有则直接拦截，提示不允许打包还款(担保试算)
        //账期制：统一迁移到V3.0.0试算
        RepayTrialResp repayTrialResp = gray2RepayTrialV3(req);
        if (repayTrialResp != null) {
            //兼容需要：对于v2试算结果，试算结果如果是折扣券需要转换成抵扣券返回
            repayTrialResp.getPaymentTypeList().forEach(paymentTypeList -> paymentTypeList.forEach(paymentType -> {
                if (PayType.isDeductPay(paymentType.getPayType())) {
                    paymentType.setPayType(PayType.COUPON_PAY);
                }
            }));
            return repayTrialResp;
        }
        return repayApplyBizFlowService.repayTrial(req);
    }

    private void preCheck(RepayTrialReq req) {
        if(RepayCategory.isStage(req.getRepayCategory()) && CollectionUtils.isEmpty(req.getStageRepayTrialList())){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_TRIAL_ERROR,"分期制试算订单信息不能为空");
        }
        if(RepayCategory.isOrder(req.getRepayCategory()) && CollectionUtils.isEmpty(req.getStageRepayTrialList())){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_TRIAL_ERROR,"订单制试算订单信息不能为空");
        }
    }

    /**
     * 还款试算归口接口，用于替代原来还款试算 1.0 和 2.0 接口
     * 该接口内部逻辑不通过 Bizflow 实现，完全对接 feecalculator v3+接口，流程控制由 feecalculator 实现
     * 首先使用于小贷+担保项目，后续将整合所有资方、包括大地、头条等流程的还款试算
     * 后续还款领域所有试算接口将基于该接口扩展，后台使用基于新版本 Bizflow 的独立流程
     *
     * @param repayTrialReqV3 还款试算请求对象
     * @return RepayTrialRespV3
     * @see 1.0 /repay_trial
     * @see 2.0 /repay_trial/v2.0.0
     * created by lujie  2020-12-15 14:26:53
     * add @ApiIgnore,后续各业务系统直接调用算费进行试算。
     */
    @ApiOperation("还款试算-v3.0.0")
    @RequestMapping(value = "/repay_trial/v3.0.0", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    @ApiIgnore
    @Deprecated
    public RepayTrialRespV3 repayTrialV3(@Valid @RequestBody RepayTrialReqV3 repayTrialReqV3) {
        return repayTrialService.repayTrialV3(repayTrialReqV3);
    }

    /**
     * 因为V3.0.0不能完全覆盖所有试算场景，所以还款试算V2.0.0 接口升级 V3.0.0 需要按照一定的规则进行
     * 3.
     */
    private RepayTrialResp gray2RepayTrialV3(RepayTrialReq req) {
        if (checkUseV3(req)) {
            // 还款试算请求报文转换 V2->V3
            RepayTrialReqV3 repayTrialReqV3 = repayTrialV3Tool.convert2RepayTrialReqV3(req);
            // 调用V3试算接口
            RepayTrialRespV3 repayTrialRespV3 ;
            try {
                repayTrialRespV3 = repayTrialService.repayTrialV3(repayTrialReqV3);
            } catch (Exception e){
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR, REUtils.mappingResultDesc(e.getMessage()));
            }
            // 还款试算请求报文转换 V3->V2
            return repayTrialV3Tool.convert2RepayTrialResp(repayTrialRespV3);
        }
        //部分资方只能使用V3试算接口，则抛出错误提示
        return null;
    }

    private Boolean checkUseV3(RepayTrialReq req) {
        if(RepayCategory.isBill(req.getRepayCategory()) || RepayCategory.isOrder(req.getRepayCategory())){
            return Boolean.TRUE;
        }
        return grayRouteService.checkRepayTrialV3(req);

    }


}
