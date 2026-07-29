package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryAllResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning.*;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.IManualDeductionService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductBatchService;
import cn.caijiajia.accountingoperation.service.impl.ManualDeductionServiceImpl;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.accountingoperation.service.manualdeduct.suning.SuningService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.Objects;

/**
 * @author Gintoki-97
 * @version 2019-02-19
 */
@Api("人工扣款")
@Slf4j
@RestController
@RequestMapping("/manual_deduction")
public class ManualDeductionController {

    private static final String RESP_DEDUCTION_SUCCESS = "还款请求提交成功，系统处理中";
    private static final String RESP_TRIAL_EMPTY = "试算结果为空，没有符合条件的分期计划";

    @Autowired
    private IManualDeductionService manualDeductionService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private ManualDeductBatchService manualDeductBatchService;

    @Autowired
    private EnjoyService enjoyService;

    @Autowired
    private SuningService suningService;
    @Autowired
    private ManualDeductionServiceImpl manualDeductionServiceImpl;

    @Deprecated
    @ApiOperation("还款试算")
    @RequestMapping(value = "/trial", method = RequestMethod.POST)
    public BaseResponse repaymentTrial(@RequestBody RepaymentTrialReq repaymentTrialReq) {
        // 摩卡人工扣款下线开关检查
        manualDeductionServiceImpl.checkSwitch();
        final RepaymentTrialInput repaymentTrialInput =
                this.modelMapper.map(repaymentTrialReq, RepaymentTrialInput.class);

        RepaymentTrialOutput repaymentTrialOutput = this.manualDeductionService.repaymentTrial(repaymentTrialInput);

        RepaymentTrialResp repaymentTrialResp = null;
        BaseResponse baseResponse;
        if (repaymentTrialOutput != null) {
            repaymentTrialResp = buildExceedStatus(repaymentTrialOutput);
            manualDeductionService.buildTuominResp(repaymentTrialResp);
            manualDeductionService.filterStatusResp(repaymentTrialResp, repaymentTrialReq.getCalType());
            baseResponse = BaseResponse.ok();
        } else {
            baseResponse = BaseResponse.no(RESP_TRIAL_EMPTY);
        }

        return baseResponse.addParam("repaymentTrialResult", repaymentTrialResp);
    }

    @Deprecated
    private RepaymentTrialResp buildExceedStatus(RepaymentTrialOutput repaymentTrialOutput) {
        RepaymentTrialResp repaymentTrialResp;
        repaymentTrialResp = this.modelMapper.map(repaymentTrialOutput, RepaymentTrialResp.class);
        if (CollectionUtils.isEmpty(repaymentTrialResp.getOrderInfoList())) {
            return repaymentTrialResp;
        }
        repaymentTrialResp.getOrderInfoList().forEach(v -> {
            String orderNo = v.getOrderNo();
            // 本来应该是在上游用getOrdersInfo接口，但是考虑到可能出现的问题，只能在此新调用getOrdersInfo接口
            // 目的解决GetOrders中用订单号获取不到逾期状态的问题
            StageOrdersResp ordersInfo = delegatorBuildService.getOrdersInfo(StageOrdersReq.builder().orderNo(Lists.newArrayList(orderNo)).includePlan(true).build());
            if (!Objects.isNull(ordersInfo) && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                OrdersInfo ordersInfo1 = ordersInfo.getOrdersInfoList().get(0);

                v.getPlanInfoList().forEach(v2 -> {
                    ordersInfo1.getPlanInfoList().forEach(k -> {
                        if (StringUtils.equals(k.getStagePlanNo(), v2.getStagePlanNo()) && StringUtils.isBlank(v2.getExceedStatus())) {
                            v2.setExceedStatus(k.getExceedStatus());
                        }
                        if (StringUtils.equals(k.getStagePlanNo(), v2.getStagePlanNo())) {
                            v2.setRepaymentDate(k.getRepaymentDate());
                            v2.setLendStatus(k.getLendStatus());
                        }
                    });
                });
            }
        });
        return repaymentTrialResp;
    }

    @Deprecated
    @ApiOperation("人工扣款提交")
    @RequestMapping(value = "/submit", method = RequestMethod.POST)
    public BaseResponse manualDeduction(@Valid @RequestBody ManualDeductionReq manualDeductionReq) {
        // 摩卡人工扣款下线开关检查
        manualDeductionServiceImpl.checkSwitch();
        // ~ Parameter mapping
        final ManualDeductionInput manualDeductionInput =
                this.modelMapper.map(manualDeductionReq, ManualDeductionInput.class);

        // ~ Service call
        this.manualDeductionService.manualDeduction(manualDeductionInput);
        return BaseResponse.ok(RESP_DEDUCTION_SUCCESS);
    }

    /**
     * <p>查询已提交扣款的历史数据。</p>
     *
     * <p>此接口不会查询老的扣款接口所处理过的数据，并且数据状态
     * 并不是实时准确的，扣款状态的变动会比真实状态晚一段时间。</p>
     */
    @Deprecated
    @ApiOperation("查询扣款历史记录")
    @RequestMapping(value = "/query", method = RequestMethod.GET)
    public ManualDeductionQueryResp queryDeductionHistory(ManualDeductionQueryReq manualDeductionQueryReq) {
        // 摩卡人工扣款下线开关检查
        manualDeductionServiceImpl.checkSwitch();
        // ~ Parameter mapping
        final ManualDeductionQueryInput manualDeductionQueryInput =
                this.modelMapper.map(manualDeductionQueryReq, ManualDeductionQueryInput.class);

        // ~ Service call
        ManualDeductionQueryOutput manualDeductionQueryOutput =
                this.manualDeductionService.manualDeductionQuery(manualDeductionQueryInput);
        if (manualDeductionQueryOutput == null) {
            return new ManualDeductionQueryResp();
        }

        return this.modelMapper.map(manualDeductionQueryOutput, ManualDeductionQueryResp.class);
    }

    @Deprecated
    @RequestMapping(value = "/middleCheckTrial", method = RequestMethod.POST)
    public CheckTrialResp checkTrialResp(@Valid @RequestBody ManualDeductionReq manualDeductionReq) {
        // 摩卡人工扣款下线开关检查
        manualDeductionServiceImpl.checkSwitch();
        final ManualDeductionInput manualDeductionInput = modelMapper.map(manualDeductionReq, ManualDeductionInput.class);
        return manualDeductionService.checkTrialResp(manualDeductionInput);
    }

    /**
     * 人工扣款-查询接口
     *
     * @param manualDeductInfoQueryReq
     * @return
     */
    @ApiOperation("人工扣款-查询接口")
    @RequestMapping(value = "/manualOrderQuery", method = RequestMethod.POST)
    public ManualDeductInfoQueryResp manualOrderQuery(@RequestBody @Valid ManualDeductInfoQueryReq manualDeductInfoQueryReq) {
        return manualDeductCommonService.manualOrderQuery(manualDeductInfoQueryReq);
    }

    /**
     * 人工扣款-试算接口
     *
     * @param manualDeductionTrailReq
     * @return
     */
    @ApiOperation("人工扣款-试算接口")
    @RequestMapping(value = "/manualTrail", method = RequestMethod.POST)
    public ManualDeductionTrailResp manualDeductTrail(@RequestBody @Valid ManualDeductionTrailReq manualDeductionTrailReq) {
        return manualDeductCommonService.manualDeductTrail(manualDeductionTrailReq);

    }

    /**
     * 人工扣款-Ares查询试算接口
     * @param manualDeductionAresTrailReq
     * @return
     */
    @ApiOperation("人工扣款-试算接口")
    @PostMapping("/manualDeductAresTrail")
    public ManualDeductionAresTrailResp manualDeductAresTrail(@RequestBody @Valid ManualDeductionAresTrailReq manualDeductionAresTrailReq){
        return manualDeductCommonService.manualDeductAresTrail(manualDeductionAresTrailReq);
    }

    /**
     * 人工扣款-Ares提交接口
     * @param manualDeductionAresSubmitReq
     * @return
     */
    @ApiOperation("人工扣款-Ares提交接口")
    @PostMapping("/manualDeductAresSubmit")
    public ManualDeductionAresSubmitResp manualDeductAresSubmit(@RequestBody @Valid ManualDeductionAresSubmitReq manualDeductionAresSubmitReq){
        return manualDeductCommonService.manualDeductAresSubmit(manualDeductionAresSubmitReq);
    }

    /**
     * 人工扣款-提交接口
     *
     * @param manualDeductionSubmitReq
     * @return
     */
    @ApiOperation("人工扣款-提交接口")
    @RequestMapping(value = "/manualSubmit", method = RequestMethod.POST)
    public ManualDeductionSubmitResp manualDeductSubmit(@RequestBody @Valid ManualDeductionSubmitReq manualDeductionSubmitReq) {
        ManualDeductionSubmitInput input = new ManualDeductionSubmitInput();
        String deductCardId = manualDeductionSubmitReq.getDeductCardId();
        String cardNumberBeEmpty = manualDeductionSubmitReq.getCardNumberBeEmpty();
        boolean cardNumberBeEmptyFlag = Constants.Y.equals(cardNumberBeEmpty);
        boolean deductCardIdFlag = StringUtils.isBlank(deductCardId);

        if (!cardNumberBeEmptyFlag && !Constants.N.equals(cardNumberBeEmpty)) {
            throw new CjjClientException(9999, "参数错误");
        }
        if (!cardNumberBeEmptyFlag && deductCardIdFlag) {
            throw new CjjClientException(9999, "请选择扣款卡号");
        }
        if (cardNumberBeEmptyFlag && deductCardIdFlag) {
            // 卡Id默认值
            manualDeductionSubmitReq.setDeductCardId("-1");
        }
        input.setBatch(false);
        input.setBatchNo("");
        input.setManualDeductionSubmitReq(manualDeductionSubmitReq);
        return manualDeductCommonService.manualDeductSubmit(input);

    }

    /**
     * 人工扣款-历史查询接口
     *
     * @param manualDeductionHisQueryReq
     * @return
     */
    @ApiOperation("人工扣款-历史查询接口")
    @RequestMapping(value = "/manualDeductHistory", method = RequestMethod.POST)
    public ManualDeductionHisQueryResp manualDeductHistory(@RequestBody @Valid ManualDeductionHisQueryReq manualDeductionHisQueryReq) {
        return manualDeductCommonService.manualDeductHistory(manualDeductionHisQueryReq);
    }

    /**
     * 人工扣款-Ares历史查询接口
     *
     * @param manualDeductionAresHisQueryReq
     * @return
     */
    @ApiOperation("人工扣款-Ares历史查询接口")
    @PostMapping("/manualDeductAresHistory")
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
    public ManualDeductionHisQueryResp manualDeductAresHistory(@RequestBody @Valid ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq) {
        return manualDeductCommonService.manualDeductAresHistory(manualDeductionAresHisQueryReq);
    }

    /**
     * 批量订单扣款接口
     *
     * @param manualDeductionBatchReq
     * @return
     */
    @ApiOperation("批量订单扣款接口")
    @RequestMapping(value = "/batchManualDeduct", method = RequestMethod.POST)
    public ManualDeductionBatchResp batchManualDeduct(@RequestBody @Valid ManualDeductionBatchReq manualDeductionBatchReq) {
        return manualDeductCommonService.batchManualDeduct(manualDeductionBatchReq);
    }

    /**
     * 批量订单扣款接口
     *
     * @param manualDeductionBatchReqV2
     * @return
     */
    @ApiOperation("批量订单扣款接口")
    @RequestMapping(value = "/batchManualDeductV2", method = RequestMethod.POST)
    public ManualDeductionBatchResp batchManualDeductV2(@RequestBody @Valid ManualDeductionBatchReqV2 manualDeductionBatchReqV2) {
        return manualDeductCommonService.batchManualDeductV2(manualDeductionBatchReqV2);
    }

    /**
     * 批量人工扣款查询
     * @param manualDeductionBatchQueryReq
     * @return
     */
    @ApiOperation("批量人工扣款查询")
    @PostMapping("/manualDeductionBatchQuery")
    public ManualDeductionBatchQueryResp manualDeductionBatchQuery(@RequestBody @Valid ManualDeductionBatchQueryReq manualDeductionBatchQueryReq){
        return manualDeductBatchService.manualDeductionBatchQuery(manualDeductionBatchQueryReq);
    }

    /**
     * 批量人工扣款明细查询
     * @param manualDeductionBatchQueryReq
     * @return
     */
    @ApiOperation("批量人工扣款明细查询")
    @PostMapping("/manualDeductionBatchInfoQuery")
    public ManualDeductionBatchQueryInfoResp manualDeductionBatchInfoQuery(@RequestBody @Valid ManualDeductionBatchQueryReq manualDeductionBatchQueryReq){
        return manualDeductBatchService.manualDeductionBatchInfoQuery(manualDeductionBatchQueryReq);
    }


    /**
     * 渠道和资方下拉框
     *
     * @return
     */
    @ApiOperation("渠道和资方下拉框")
    @GetMapping("/channel-bank-option")
    public ChannelBankOptionResp channelBankOption() {
        return manualDeductCommonService.channelBankOption();
    }


    /**
     * 还享花人工扣款-查询
     *
     * @param enjoyQueryReq
     */
    @ApiOperation("还享花人工扣款-查询")
    @PostMapping("/enjoy-query")
    public EnjoyQueryAllResp enjoyQuery(@RequestBody @Valid EnjoyQueryReq enjoyQueryReq) {
        return enjoyService.enjoyQuery(enjoyQueryReq);
    }


    /**
     * 还享花-试算
     *
     * @param enjoyTrailReq
     * @return
     */
    @ApiOperation("还享花-试算")
    @PostMapping("/enjoy-trail")
    public EnjoyTrailResp enjoyTrail(@RequestBody @Valid EnjoyTrailReq enjoyTrailReq) {
        return enjoyService.enjoyTrail(enjoyTrailReq);
    }

    /**
     * 还享花-扣款提交
     *
     * @param enjoySubmitReq
     */
    @ApiOperation("还享花-扣款提交")
    @PostMapping("/enjoy-submit")
    public ManualDeductionSubmitResp enjoySubmit(@RequestBody @Valid EnjoySubmitReq enjoySubmitReq) {
        return enjoyService.enjoySubmit(enjoySubmitReq);
    }


    /**
     * 苏宁银行线下还款查询
     * @return
     */
    @Deprecated
    @ApiOperation("苏宁银行线下还款查询")
    @PostMapping("/suning-query")
    public SuningQueryAllResp suningQuery(@RequestBody SuningQueryAllReq suningQueryAllReq) {
        return suningService.suningQuery(suningQueryAllReq);
    }

    /**
     * 苏宁银行线下还款订单查询
     * @return
     */
    @Deprecated
    @ApiOperation("苏宁银行线下还款订单查询")
    @PostMapping("/suning-order-query")
    public SuningQueryResp suningOrderQuery(@RequestBody SuningOrderQueryReq suningOrderQueryReq) {
        return suningService.suningOrderQuery(suningOrderQueryReq);
    }

    /**
     * 苏宁银行线下还款提交
     * @return
     */
    @Deprecated
    @ApiOperation("苏宁银行线下还款提交")
    @PostMapping("/suning-submit")
    public SuningSubmitResp suningSubmit(@RequestBody @Valid SuningSubmitReq suningSubmitReq) {
        return suningService.suningSubmit(suningSubmitReq);
    }

    /**
     * Ares扣款发起次数查询
     * @param uid
     * @return
     */
    @ApiOperation("Ares扣款发起次数查询")
    @GetMapping("/manualDeductAresNum")
    public int manualDeductAresNum(@RequestParam("uid") String uid){
        return manualDeductCommonService.manualDeductAresNum(uid);
    }

}