package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.dto.*;
import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.*;
import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.fundcore.bo.ThirdSerialReq;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepay;
import cn.caijiajia.fundcore.bo.reconciliation.ReconDiffLogBo;
import cn.caijiajia.fundcore.bo.reconciliation.ReconSummaryBo;
import cn.caijiajia.fundcore.bo.req.CommFundWallReq;
import cn.caijiajia.fundcore.bo.req.FileNotifyReq;
import cn.caijiajia.fundcore.bo.req.FileOperateReq;
import cn.caijiajia.fundcore.bo.req.SupplementaryFileReq;
import cn.caijiajia.fundcore.bo.stageorder.StageOrderListForDeregisterCheckResp;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.bankgateway.common.req.ConfirmPageInfoReq;
import cn.caijiajia.bankgateway.common.resp.ConfirmPageInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.FundWallMessageService;
import cn.caijiajia.fundcore.service.confirm.ConfirmPageInfoService;
import cn.caijiajia.fundcore.service.duesettlement.DueSettlementRequest;
import cn.caijiajia.fundcore.service.duesettlement.GetAndUploadDueSettlementDataService;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemInfoService;
import cn.caijiajia.fundcore.service.fundcore.income.PreCheckIncomeNotifyService;
import cn.caijiajia.fundcore.service.fundcore.notify.FileNotifyBridge;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ReconFixReconService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.CreditRepayService;
import cn.caijiajia.fundcore.service.standard.FundStandFileNotifyService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.logmonitor.util.TraceLogData;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Splitter;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;

/**
 * Created by heshuyuan on 17/10/30.
 */
@Api(description = "FundCore核心API类")
@RestController
@Slf4j
public class BankAppController {

    @Autowired
    private InputItemInfoService inputItemInfoService;
    @Autowired
    private FundCoreService fundCoreService;
    @Autowired
    private CreditRepayService creditRepayService;
    @Autowired
    private IRepayService repayService;
    @Resource
    private ReconFixReconService reconFixReconService;

    @Autowired
    private PreCheckIncomeNotifyService preCheckIncomeNotifyService;

    @Autowired
    private ClearingCommonService clearingCommonService;
    @Autowired
    private FundWallMessageService fundWallMessageService;

    @Autowired
    private GetAndUploadDueSettlementDataService getAndUploadDueSettlementDataService;

    @Autowired
    private EquityOrderService equityOrderService;

    @Autowired
    private FundStandFileNotifyService fundStandFileNotifyService;

    @Autowired
    private ConfirmPageInfoService confirmPageInfoService;

    @RequestMapping(value = "/queryConfirmPageInfo", method = RequestMethod.POST)
    @ApiOperation(value = "查询资方确认页信息")
    public ConfirmPageInfoResp queryConfirmPageInfo(@RequestBody @Valid ConfirmPageInfoReq req) {
        return confirmPageInfoService.queryConfirmPageInfo(req);
    }

    @RequestMapping(value = "/openAcct", method = RequestMethod.POST)
    @ApiOperation(value = "开户申请")
    public OpenAcctResp openAcct(@ApiParam(name = "openAcctReq", value = "开户申请请求报文", required = true) @RequestBody OpenAcctReq openAcctReq) {
        return fundCoreService.openAcct(openAcctReq);
    }

    @RequestMapping(value = "/preLend", method = RequestMethod.POST)
    @ApiOperation(value = "预借款申请")
    public PreLendResp preLend(@ApiParam(name = "preLendReq", value = "预借款申请请求报文", required = true)
                               @RequestBody PreLendReq preLendReq) {
        return fundCoreService.preLend(preLendReq);
    }

    /**
     * 授信申请
     *
     * @param applyCreditReq
     * @return
     */
    @ApiOperation(value = "授信申请")
    @RequestMapping(value = "/applyCredit", method = RequestMethod.POST)
    public ApplyCreditResp applyCredit(@ApiParam(name = "applyCreditReq", value = "授信申请请求报文", required = true)
                                       @RequestBody ApplyCreditReq applyCreditReq) {
        return fundCoreService.applyCredit(applyCreditReq);
    }

    @ApiOperation(value = "授信状态查询")
    @RequestMapping(value = "/queryCreditInfo", method = RequestMethod.POST)
    public CreditInfoMsg queryCreditInfo(@ApiParam(name = "creditInfoDto", value = "授信状态查询请求报文", required = true)
                                         @RequestBody CreditInfoDto creditInfoDto) {
        return fundCoreService.queryCreditInfo(creditInfoDto);
    }

    /**
     * 获取授信账户信息
     *
     * @param req
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "授信账户信息查询")
    @RequestMapping(value = "/getCreditAccountInfo", method = {RequestMethod.GET, RequestMethod.POST})
    public CreditAccountResp getCreditAccountInfo(CreditAccountReq req) {
        return fundCoreService.getCreditAccountInfo(req);
    }

    /**
     * uid/adjustCreditLimit
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "调价接口")
    @RequestMapping(value = "/adjustCreditLimit", method = {RequestMethod.POST})
    public void adjustCreditLimit(@RequestBody AdjustCreditLimitReq req) {
        fundCoreService.receiveAdjustCreditLimit(req);
    }

    /**
     * 授信账户信息查询-资方共用
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "授信账户信息查询-资方共用")
    @RequestMapping(value = "/getCreditAccountInfoCommon", method = {RequestMethod.GET, RequestMethod.POST}, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public String getCreditAccountInfoCommon(@RequestBody CreditAccountReq req) {
        log.info("getCreditAccountInfoCommon 授信账户信息查询-资方共用 入参,{},{}", req.getUid(), req.getBank());
        CreditAccountRespExtend creditAccountRespExtend = fundCoreService.getCreditAccountInfoCommon(req);
        log.info("getCreditAccountInfoCommon 授信账户信息查询-资方共用 出参,{},{}", creditAccountRespExtend, creditAccountRespExtend.getUid());
        return JSONObject.toJSONString(creditAccountRespExtend);
    }

    /**
     * * 查询可用分期期数信息
     *
     * @param getAvailableStagesReq
     * @return
     */
    @ApiOperation(value = "可用分期期数信息查询")
    @RequestMapping(value = "/getAvailableStages", method = {RequestMethod.GET, RequestMethod.POST})
    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq getAvailableStagesReq) {
        return fundCoreService.getAvailableStages(getAvailableStagesReq);
    }

    @ApiOperation(value = "调查问卷问题获取")
    @RequestMapping(value = "/getFirstLoanQuestions", method = {RequestMethod.GET, RequestMethod.POST})
    public List<FirstLoanQuestion> getFirstLoanQuestions(GetFirstLoanQuestionReq getFirstLoanQuestionReq) {
        return new ArrayList<>();
    }

    /**
     * 放款试算
     *
     * @param req
     * @return
     */
    @LogAopSlice(logBizKey = "fundcore_lend_scheme", traceCostTime = true)
    @ApiOperation(value = "放款前资方还款计划试算")
    @RequestMapping(value = "/queryStageOrderTrialInfo", method = RequestMethod.POST)
    public StageOrderTrialResp queryStageOrderTrialInfo(@ApiParam(name = "req", value = "放款前资方还款计划试算请求报文", required = true)
                                                        @RequestBody StageOrderTrialReq req) {
        TraceLogData.setExtensionPoint("bank", req.getBank());
        TraceLogData.setExtensionPoint("assetId", req.getAssetId());
        return fundCoreService.queryStageOrderTrialInfo(req);
    }

    /**
     * 放款入口
     *
     * @param cipherRequest
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "放款申请")
    @RequestMapping(value = "/lend", method = RequestMethod.POST)
    public Map<String, Object> lend(@ApiParam(name = "cipherRequest", value = "加密后放款请求报文", required = true)
                                    @RequestBody CipherRequest cipherRequest) throws Exception {
        return fundCoreService.lend(cipherRequest);
    }

    /**
     * 获取借款订单
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "订单信息查询")
    @RequestMapping(value = "/getStageOrder", method = RequestMethod.POST)
    public BankStageOrderBo getStageOrder(@ApiParam(name = "req", value = "订单信息查询请求报文", required = true)
                                          @RequestBody GetStageOrderReq req) {
        return fundCoreService.getStageOrder(req);
    }

    /**
     * 获取借款订单列表
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "订单信息查询")
    @RequestMapping(value = "/getStageOrderLists", method = RequestMethod.POST)
    public List<BankStageOrderBo> getStageOrderLists(@ApiParam(name = "req", value = "订单信息查询请求报文", required = true)
                                                     @RequestBody GetStageOrderReq req) {
        List<String> orderNoList = req.getOrderNoList();
        List<BankStageOrderBo> stageOrderBoList = new LinkedList<>();
        if (CollectionUtils.isNotEmpty(orderNoList)) {
            orderNoList.forEach(orderNo -> {
                BankStageOrderBo stageOrder = null;
                try {
                    req.setOrderNo(orderNo);
                    stageOrder = fundCoreService.getStageOrder(req);
                } catch (Exception e) {
                    log.warn("批量获取订单接口处理异常,{}", JSON.toJSONString(req), e);
                }
                stageOrderBoList.add(stageOrder);
            });
        }
        return stageOrderBoList;
    }

    /**
     * 根据借据号获取借款订单
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "借据号查询订单信息")
    @RequestMapping(value = "/getStageOrderByLoanReceipt", method = RequestMethod.POST)
    public BankStageOrderBo getStageOrderByLoanReceipt(@ApiParam(name = "req", value = "借据号查询订单信息请求报文", required = true)
                                                       @RequestBody GetLoanReceiptReq req) {
        return fundCoreService.getStageOrder(req);
    }

    /**
     * 借款结果查询接口
     *
     * @param form
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "放款结果查询")
    @RequestMapping(value = "/queryTradeStatus", method = RequestMethod.POST)
    public Map<String, Object> queryTradeStatus(@ApiParam(name = "form", value = "放款结果查询请求报文", required = true)
                                                @RequestBody QueryTradeReq form) throws Exception {
        return fundCoreService.queryTradeStatus(form);
    }

    /**
     * 支持银行卡列表
     *
     * @param querySupportBankReq
     * @return
     */
    @ApiOperation(value = "银行卡支持列表查询")
    @RequestMapping(value = "/querySupportBank", method = RequestMethod.POST)
    public QuerySupportBankResp querySupportBank(@ApiParam(name = "querySupportBankReq", value = "支持银行卡列表查询请求报文", required = true)
                                                 @RequestBody QuerySupportBankReq querySupportBankReq) {
        return fundCoreService.querySupportBank(querySupportBankReq);
    }

    /**
     * 银行卡绑卡进度查询
     *
     * @param validationLogDto
     * @return
     */
    @ApiOperation(value = "银行卡绑卡进度查询")
    @RequestMapping(value = "/queryValidationInfo", method = RequestMethod.POST)
    public ValidationLogDto queryValidationInfo(@ApiParam(name = "ValidationLogDto", value = "银行卡绑卡进度", required = true)
                                                @RequestBody ValidationLogDto validationLogDto) {
        return fundCoreService.queryValidationInfo(validationLogDto);
    }

    /**
     * 预还款
     *
     * @param preRepayReq
     * @return
     */
    @ApiOperation(value = "预还款试算")
    @RequestMapping(value = "/preRepay", method = RequestMethod.POST)
    public PreRepayResp preRepay(@ApiParam(name = "preRepayReq", value = "预还款试算请求报文", required = true)
                                 @RequestBody PreRepayReq preRepayReq) {
        return fundCoreService.preRepay(preRepayReq);
    }

    /**
     * 还款
     *
     * @param cipherRequest
     * @return
     */
    @ApiOperation(value = "还款申请")
    @RequestMapping(value = "/repay", method = RequestMethod.POST)
    public RepayResp repay(@ApiParam(name = "cipherRequest", value = "加密还款请求报文", required = true)
                           @RequestBody CipherRequest cipherRequest) throws Exception {
        return fundCoreService.repay(cipherRequest);
    }

    /**
     * 多订单还款
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "多订单还款申请")
    @RequestMapping(value = "/repayLists", method = RequestMethod.POST)
    public RepayResp repayLists(@ApiParam(name = "req", value = "多订单还款请求报文", required = true)
                                @RequestBody RepayListsReq req) throws Exception {
        return fundCoreService.repayLists(req);
    }

    /**
     * 以下针对大地的逻辑:
     * 1.结清还款：
     * a)先调用大地结清试算
     * b)如果结清金额<trialAmount 或者 trialAmount==null 到d
     * c)如果结清试算金额>trialAmount  到e
     * d)按照结清金额返回余额成分
     * e)按照trialmount金额调入账明细查询接口，并返回
     * 2.单期还款:
     * a)按照trialmount金额调入账明细查询接口，并返回
     * 3.多期非结清还款:不支持
     **/
    @ApiOperation(value = "还款分账明细查询")
    @RequestMapping(value = "/commonRepayTrial", method = RequestMethod.POST)
    public CommonRepayTrialResp commonRepayTrial(@ApiParam(name = "req", value = "结清金额试算请求报文", required = true)
                                                 @RequestBody CommonRepayTrialReq req) throws Exception {
        return repayService.getPaymentQuery(req);
    }

    /**
     * 查询还款状态
     *
     * @param queryTradeReq
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "还款结果查询")
    @RequestMapping(value = "/queryRepayStatus", method = RequestMethod.POST)
    public RepayResp queryRepayStatus(@ApiParam(name = "queryTradeReq", value = "还款结果查询请求报文", required = true)
                                      @RequestBody QueryTradeReq queryTradeReq) throws Exception {
        return fundCoreService.queryRepayStatus(queryTradeReq);
    }

    /**
     * 通过assetId查询当前的放款量
     *
     * @param inputItemReqs
     * @return
     */
    @ApiOperation(value = "日放款量查询")
    @RequestMapping(value = "/queryInputItemInfo/{bank}", method = RequestMethod.POST)
    public Map<String, Object> queryInputItemInfo(@ApiParam(name = "bank", value = "资方名称", required = true)
                                                  @PathVariable String bank,
                                                  @ApiParam(name = "inputItemReqs", value = "输入项", required = true)
                                                  @RequestBody List<InputItemReq> inputItemReqs) {
        return inputItemInfoService.queryInputItemInfo(bank, inputItemReqs);
    }

    /**
     * 绑卡申请
     *
     * @param tryBindCardReq
     * @return
     */
    @ApiOperation(value = "绑卡申请")
    @RequestMapping(value = "/tryBindCard", method = RequestMethod.POST)
    public TryBindCardResp tryBindCard(@ApiParam(name = "tryBindCardReq", value = "绑卡申请请求报文", required = true)
                                       @RequestBody TryBindCardReq tryBindCardReq) {
        return fundCoreService.tryBindCard(tryBindCardReq);
    }


    /**
     * 是否需要人脸识别
     *
     * @param needFaceDetectReq
     * @return
     */
    @ApiOperation(value = "是否人脸识别")
    @RequestMapping(value = "/needFaceDetect", method = RequestMethod.POST)
    public NeedFaceDetectResp needFaceDetect(@ApiParam(name = "needFaceDetectReq", value = "是否人脸识别请求报文", required = true)
                                             @RequestBody NeedFaceDetectReq needFaceDetectReq) {
        return fundCoreService.needFaceDetect(needFaceDetectReq);
    }

    /**
     * 绑卡确认
     *
     * @param confirmBindCardReq
     * @return
     */
    @ApiOperation(value = "绑卡确认")
    @RequestMapping(value = "/confirmBindCard", method = RequestMethod.POST)
    public ConfirmBindCardResp confirmBindCard(@ApiParam(name = "confirmBindCardReq", value = "绑卡确认请求报文", required = true)
                                               @RequestBody ConfirmBindCardReq confirmBindCardReq) {
        return fundCoreService.confirmBindCard(confirmBindCardReq);
    }

    /**
     * 信托余额查询assetid列表
     *
     * @return
     */
    @ApiOperation(value = "信托余额查询")
    @RequestMapping(value = "/queryTrustAccount/{assetId}", method = RequestMethod.GET)
    public QueryTrustAccountResponse queryTrustAccount(@ApiParam(name = "assetId", value = "资产包名称", required = true)
                                                       @PathVariable String assetId,
                                                       QueryTrustAccountRequest queryTrustAccountReq) {
        return fundCoreService.queryTrustAccount(assetId, queryTrustAccountReq);
    }

    /**
     * @param req
     * @return
     */
    @ApiOperation(value = "资方扣款记录查询")
    @RequestMapping(value = "/getBankDeductLogs", method = RequestMethod.GET)
    public BankDeductLogResp getBankDeductLogs(BankDeductLogReq req) {
        return fundCoreService.getBankDeductLogs(req);
    }

    @ApiOperation(value = "线下还款执行")
    @RequestMapping(value = "/runOfflineRepay", method = RequestMethod.POST)
    public void runOfflineRepay(@ApiParam(name = "offlineRepays", value = "线下还款列表", required = true)
                                @RequestBody List<OfflineRepay> offlineRepays) {
        creditRepayService.runOfflineRepay(offlineRepays);
    }

    /**
     * 借款用途查询
     *
     * @param getLoanUseReq
     * @return
     */
    @ApiOperation(value = "借款用途查询")
    @RequestMapping(value = "/getLoanUse", method = RequestMethod.GET)
    public List<GetLoanUseResp> getLoanUse(@ApiParam(name = "getLoanUseReq", value = "借款用途查询请求报文", required = true)
                                           GetLoanUseReq getLoanUseReq) {
        return fundCoreService.getLoanUse(getLoanUseReq);
    }

    /**
     * 触发查询人行征信报告
     *
     * @param form
     * @return
     */
    @ApiOperation(value = "人行征信报告查询")
    @RequestMapping(value = "/applyCreditPortrait", method = RequestMethod.POST)
    public Object applyCreditPortrait(@ApiParam(name = "form", value = "人行征信报告查询请求报文", required = true)
                                      @Valid @RequestBody ApplyCreditPortraitForm form) {
        return fundCoreService.applyCreditPortrait(form);
    }

    /**
     * 解析文件内容
     *
     * @param reconReq
     * @return
     */
    @ApiOperation(value = "对账文件解析")
    @PostMapping(value = "/parseRecon")
    public ReconBo analysisFile(@ApiParam(name = "reconReq", value = "对账文件解析请求报文", required = true)
                                @RequestBody ParseReconReq reconReq) {
        return fundCoreService.parseRecon(reconReq);
    }


    /**
     * 还款试算金额
     *
     * @param bank
     * @param stageOrderNo
     * @return
     */
    @ApiOperation(value = "还款金额试算")
    @RequestMapping(value = "/repayTrial", method = RequestMethod.GET)
    public Integer repayTrial(@ApiParam(name = "bank", value = "资方名称", required = true) String bank,
                              @ApiParam(name = "stageOrderNo", value = "订单号", required = true) String stageOrderNo) throws Exception {
        return fundCoreService.getRepayTrial(stageOrderNo, bank);
    }

    /**
     * 还款试算金额
     *
     * @param bank
     * @param stageOrderNo
     * @return
     */
    @ApiOperation(value = "已还款金额拆分详情")
    @RequestMapping(value = "/getPlanDetail", method = RequestMethod.GET)
    public PlanDetail getPlanDetail(@ApiParam(name = "bank", value = "资方名称", required = true) String bank,
                                    @ApiParam(name = "stageOrderNo", value = "订单号", required = true) String stageOrderNo,
                                    @ApiParam(name = "stages", value = "期次", required = true) String stages) throws Exception {
        Splitter split = Splitter.on(',').trimResults().omitEmptyStrings();
        List<String> stageList = split.splitToList(stages);
        return fundCoreService.getPlanDetail(stageOrderNo, stageList);
    }

    @Autowired
    private FileNotifyBridge fileNotifyBridge;

    /**
     * 文件传输
     * C
     *
     * @param params
     * @return
     */
    @ApiOperation(value = "文件传输通知")
    @PostMapping(value = "/fileNotify")
    public CommonResult fileNotify(@ApiParam(name = "params", value = "文件传输通知请求报文", required = true)
                                   @RequestBody FileNotifyReq params) {
        return fileNotifyBridge.connectAndNotify(params);
    }

    @Resource
    private CommonService commonService;

    /**
     * 入账消息核心回传
     *
     * @param incomeNotify
     * @return
     */
    @ApiOperation(value = "入账消息通知")
    @PostMapping(value = "/incomeNotify")
    public void incomeNotify(@ApiParam(name = "incomeNotify", value = "入账消息通知请求报文", required = true)
                             @RequestBody IncomeNotify incomeNotify) {
        fundCoreService.incomeNotify(incomeNotify);
    }

    @ApiOperation(value = "默认卡信息查询")
    @RequestMapping(value = "/getDefaultCard", method = RequestMethod.GET)
    public DefaultCardInfo getDefaultCard(@Valid GetDefaultCard getDefaultCard) {
        return fundCoreService.getDefaultCardInfo(getDefaultCard);
    }

    /**
     * 退汇申请接口
     *
     * @param orderReexChangeReq
     */
    @ApiOperation(value = "退汇申请")
    @RequestMapping(value = "/orderReexChangeApply", method = RequestMethod.POST)
    public OrderReexChangeBo orderReexChangeApply(@ApiParam(name = "orderReexChangeReq", value = "退汇申请请求报文", required = true)
                                                  @RequestBody OrderReexChangeReq orderReexChangeReq) {
        return fundCoreService.orderReexChangeApply(orderReexChangeReq);
    }

    /**
     * 退汇结果查询接口
     *
     * @param reexChangeReq
     * @return
     */
    @ApiOperation(value = "退汇申请结果查询")
    @RequestMapping(value = "/orderReexChangeQuery", method = RequestMethod.POST)
    public List<OrderReexChangeBo> orderReexChangeQuery(@ApiParam(name = "reexChangeReq", value = "退汇结果查询请求报文", required = true)
                                                        @RequestBody OrderReexChangeReq reexChangeReq) {
        return fundCoreService.orderReexChangeQuery(reexChangeReq);
    }

    /**
     * 查询订单相关信息
     *
     * @param getOrderInfoBo
     * @return
     */
    @ApiOperation(value = "订单信息查询")
    @RequestMapping(value = "/getOrderInfos", method = RequestMethod.POST)
    public QueryOrderStatusResp getOrderInfos(@ApiParam(name = "getOrderInfoBo", value = "订单信息查询请求报文", required = true)
                                              @RequestBody GetOrderInfoBo getOrderInfoBo) {
        return fundCoreService.getOrderInfos(getOrderInfoBo);
    }

    @ApiOperation(value = "合同参数查询")
    @PostMapping(value = "/contractParams")
    public ContractParamsResp getContractParams(@ApiParam(name = "contractReq", value = "合同参数查询请求报文", required = true)
                                                @RequestBody ContractReq contractReq) {
        return fundCoreService.getContractParams(contractReq);
    }

    @ApiOperation(value = "准入结果查询")
    @GetMapping(value = "/queryAdmissionResult")
    public QueryAdmissionResultResp queryAdmissionResult(@ApiParam(name = "req", value = "准入结果查询请求字段")
                                                         @Valid QueryAdmissionResultReq req) {
        return fundCoreService.queryAdmissionResult(req);
    }

    @ApiOperation(value = "补件项查询")
    @RequestMapping(value = "/querySupplementItems", method = RequestMethod.POST)
    public SupplementItemsResp querySupplementItems(@ApiParam(name = "supplementItemsReq", value = "补件项查询请求报文", required = true)
                                                    @RequestBody SupplementItemsReq supplementItemsReq) {
        return fundCoreService.querySupplementItems(supplementItemsReq);
    }

    @ApiOperation(value = "资方结清金额查询")
    @RequestMapping(value = "/fundCanSettleAmount", method = RequestMethod.POST)
    public FundCanSettleResp getFundCanSettleAmount(@ApiParam(name = "fundCanSettleReq", value = "资方结清金额查询请求报文", required = true)
                                                    @RequestBody FundCanSettleReq fundCanSettleReq) {
        return fundCoreService.getFundCanSettleAmount(fundCanSettleReq);
    }

    /**
     * 撞库取数使用
     * 用户是否可以在资方授信（返回PASS，UNPASS）
     */
    @ApiOperation(value = "资方授信准入查询")
    @RequestMapping(value = "/queryCreditAccess", method = {RequestMethod.POST, RequestMethod.GET})
    public String queryCreditAccess(@ApiParam(name = "uid", value = "用户ID") String uid,
                                    @ApiParam(name = "bank", value = "资方名称") String bank, @ApiParam(name = "idNoMd5", value = "身份证号MD5") String idNoMd5,
                                    @ApiParam(name = "phoneNoMd5", value = "手机号MD5") String phoneNoMd5,
                                    @ApiParam(name = "phoneAndIdNomd5", value = "身份证号和手机号MD5") String phoneAndIdNomd5,
                                    @ApiParam(name = "accessSerialNo", value = "准入流水号") String accessSerialNo) {
        return fundCoreService.queryCreditAccess(uid, bank, idNoMd5, phoneNoMd5, phoneAndIdNomd5, accessSerialNo);
    }

    /**
     * 借款取数使用
     * 用户是否可以借款（返回PASS，UNPASS）
     */
    @ApiOperation(value = "借款准入查询")
    @RequestMapping(value = "/queryLendAccess", method = {RequestMethod.POST, RequestMethod.GET})
    public String queryLendAccess(@ApiParam(name = "uid", value = "用户ID") String uid,
                                  @ApiParam(name = "bank", value = "资方名称") String bank) {
        return fundCoreService.queryLendAccess(uid, bank);
    }

    /**
     * 授信数据提交
     * 京东金条授信前置环节
     * 1.账户关系绑定
     * 2.授信数据提交
     * 3.授信协议查询
     */
    @ApiOperation(value = "授信数据提交")
    @RequestMapping(value = "/creditSubmit", method = {RequestMethod.POST, RequestMethod.GET})
    public ContractUrlResp creditSubmit(@RequestBody CreditSubmitReq creditSubmitReq) {
        return fundCoreService.creditSubmit(creditSubmitReq);
    }


    @ApiOperation(value = "三方支付流水号查询")
    @RequestMapping(value = "/geThirdSerial", method = RequestMethod.GET)
    public String geThirdSerial(ThirdSerialReq thirdSerialReq) {
        return fundCoreService.geThirdSerial(thirdSerialReq.getStageOrderNo(), thirdSerialReq.getStageNo());
    }

    @ApiOperation(value = "资方协议地址查询")
    @RequestMapping(value = "/contractThirdUrl", method = RequestMethod.POST)
    public String buildContractUrl(@ApiParam(name = "contractReq", value = "资方协议地址查询请求报文", required = true)
                                   @RequestBody ContractReq contractReq) {
        return fundCoreService.buildContractUrl(contractReq);
    }


    @ApiOperation(value = "资方多协议地址")
    @RequestMapping(value = "/buildMultiContractUrl", method = RequestMethod.POST)
    public ListContractUrlResp buildMultiContractUrl(@ApiParam(name = "listContractUrlReq", value = "资方多协议地址查询请求报文", required = true)
                                                     @RequestBody ListContractUrlReq listContractUrlReq) {
        return fundCoreService.buildMultiContractUrl(listContractUrlReq);
    }


    /**
     * 对账汇总查询
     *
     * @param reconDate
     * @param bank
     * @param reconResult
     * @return
     */
    @ApiOperation(value = "对账汇总查询")
    @GetMapping("/queryReconSummary")
    public List<ReconSummaryBo> querySummary(@ApiParam(name = "reconDate", value = "对账日期") String reconDate,
                                             @ApiParam(name = "bank", value = "资方名称") String bank,
                                             @ApiParam(name = "reconResult", value = "对账结果") String reconResult) {
        return reconFixReconService.querySummary(reconDate, bank, reconResult);
    }

    /**
     * 对账差异详情查询
     *
     * @param reconDate
     * @param bank
     * @param reconType
     * @param pageNum
     * @param pageSize
     * @return
     */
    @ApiOperation(value = "对账差异详情查询")
    @GetMapping("/queryDiffDetail")
    public PageInfo<ReconDiffLogBo> queryDiffDetail(@ApiParam(name = "reconDate", value = "对账日期") String reconDate,
                                                    @ApiParam(name = "bank", value = "资方名称") String bank,
                                                    @ApiParam(name = "reconType", value = "对账类型") String reconType,
                                                    @ApiParam(name = "pageNum", value = "页码")
                                                    @RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                                    @ApiParam(name = "pageSize", value = "每页条数")
                                                    @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        return reconFixReconService.queryDiffDetail(reconDate, bank, reconType, pageNum, pageSize);
    }

    @ApiOperation(value = "对账差异内容下载")
    @GetMapping("/downloadDiffDetail")
    public List<ReconDiffLogBo> downloadDiffDetail(@ApiParam(name = "bank", value = "资方名称") String bank,
                                                   @ApiParam(name = "diffLogIds", value = "差异ID") Integer[] diffLogIds) {
        return reconFixReconService.downloadDiffDetail(Arrays.asList(diffLogIds));
    }

    @ApiOperation(value = "还款计划修正")
    @PostMapping("/updateStagePlan")
    public CommonResult updateStagePlan(@ApiParam(name = "req", value = "还款计划修正请求报文", required = true)
                                        @RequestBody ReconStagePlanReq req) {
        return reconFixReconService.updateStagePlan(req.getFileName());
    }

    @ApiOperation(value = "文件格式校验")
    @GetMapping("/checkFileFormat")
    public CommonResult checkFileFormat(
            @ApiParam(name = "bank", value = "资方名称") String bank,
            @ApiParam(name = "fileName", value = "文件名称") String fileName,
            @ApiParam(name = "diffLogIds", value = "差异列表") Integer[] diffLogIds,
            @ApiParam(name = "fileContent", value = "文件内容") String fileContent) {
        return reconFixReconService.checkFileFormat(fileName, Arrays.asList(diffLogIds), fileContent);
    }

    @ApiOperation(value = "差异明细数据统计")
    @GetMapping("/countDiffLog")
    public CommonResult countDiffLog(
            @ApiParam(name = "bank", value = "资方名称") String bank,
            @ApiParam(name = "reconType", value = "对账类型") String reconType,
            @ApiParam(name = "reconDate", value = "资方名称") String reconDate) {
        return reconFixReconService.countDiffLog(reconType, reconDate);
    }

    /**
     * 批量入账消息列表核心回传
     *
     * @param incomeNotifyList
     * @return
     */
    @ApiOperation(value = "入账消息通知列表", httpMethod = "POST")
    @PostMapping(value = "/incomeNotifyList")
    public IncomeNotifyResp incomeNotifyList(@ApiParam(name = "incomeNotifyList", value = "入账消息通知请求列表报文", required = true)
                                             @RequestBody List<IncomeNotify> incomeNotifyList) {

        if (CollectionUtils.isNotEmpty(incomeNotifyList)) {
            IncomeNotifyResp preCheck = preCheckIncomeNotifyService.preCheck(incomeNotifyList);
            if (StatusEnum.FAIL.name().equals(preCheck.getRespCode())) {
                return preCheck;
            }
            for (IncomeNotify incomeNotify : incomeNotifyList) {
                try {
                    fundCoreService.incomeNotify(incomeNotify);
                } catch (Exception e) {
                    log.warn("批量入账接口处理异常,{}", JSON.toJSONString(incomeNotify), e);
                    return new IncomeNotifyResp(StatusEnum.FAIL.name(), "入账失败!原因：" + e.getMessage());
                }
            }
            return new IncomeNotifyResp(StatusEnum.SUCCESS.name(), "受理成功");
        }
        return new IncomeNotifyResp(StatusEnum.FAIL.name(), "请求列表为空");
    }

    @ApiOperation(value = "结清证明申请", httpMethod = "POST", response = OrderSettleCertApplyResp.class)
    @RequestMapping(value = "/applySettleCert", method = RequestMethod.POST)
    public OrderSettleCertApplyResp applySettleCert(@ApiParam(name = "req", value = "结清证明申请请求参数") @RequestBody OrderSettleCertApplyReq req) {
        return fundCoreService.applySettleCert(req);
    }

    @ApiOperation(value = "结清证明查询", httpMethod = "POST", response = OrderSettleCertApplyResp.class)
    @RequestMapping(value = "/querySettleCert", method = RequestMethod.POST)
    public OrderSettleCertApplyResp querySettleCert(@ApiParam(name = "req", value = "结清证明查询请求报文") @RequestBody OrderSettleCertApplyReq req) {
        return fundCoreService.querySettleCert(req);
    }

    @ApiOperation(value = "设置默认卡", httpMethod = "POST", response = CardResp.class)
    @RequestMapping(value = "/setDefaultCard", method = RequestMethod.POST)
    public CardResp setDefaultCard(@ApiParam(name = "cardReq", value = "设置默认卡", required = true)
                                   @RequestBody CardReq cardReq) {
        return fundCoreService.setDefaultCard(cardReq);
    }


    @ApiOperation(value = "sparkling还款计划同步", httpMethod = "POST", response = SparklingRepayPlanSyncResp.class)
    @RequestMapping(value = "/syncSparklingRepayPlan", method = RequestMethod.POST)
    public SparklingRepayPlanSyncResp syncSparklingRepayPlan(@ApiParam(name = "cardReq", value = "sparkling还款同步", required = true)
                                                             @RequestBody SparklingRepayPlanSyncReq req) {
        return clearingCommonService.syncSparklingRepayPlan(req);
    }

    @ApiOperation(value = "获取轻资产利率", httpMethod = "POST", response = GetLightAssetRateReq.class)
    @RequestMapping(value = "/getLightAssetRate", method = RequestMethod.POST)
    public GetLightAssetRateResp getLightAssetRate(@RequestBody GetLightAssetRateReq lightAssetRateReq) {
        return fundCoreService.getLightAssetRate(lightAssetRateReq);
    }

    @ApiOperation(value = "获取轻资产额度", httpMethod = "POST", response = GetLightAssetLimitReq.class)
    @RequestMapping(value = "/getLightAssetLimit", method = RequestMethod.POST)
    public GetLightAssetLimitResp getLightAssetLimit(@RequestBody GetLightAssetLimitReq lightAssetLimitReq) {
        return fundCoreService.getLightAssetLimit(lightAssetLimitReq);
    }

    @ApiOperation(value = "获取协议支付结果", httpMethod = "POST", response = Boolean.class)
    @RequestMapping(value = "/isFundSigned", method = RequestMethod.GET)
    public Boolean isFundSigned(@Valid CardIsSignedReq req) {
        return fundCoreService.isFundSigned(req);
    }


    @ApiOperation(value = "核心还款计划通知", httpMethod = "POST", response = Boolean.class)
    @RequestMapping(value = "/loanRepayPlanNotify", method = RequestMethod.POST)
    public Boolean loanRepayPlanNotify(@RequestBody LoanCoreRepayPlan req) {
        return fundCoreService.loanRepayPlanNotify(req);
    }

    @ApiOperation(value = "二清数据同步")
    @PostMapping(value = "/clearingDataSync")
    public void clearingDataSync(@ApiParam(name = "clearingHistoryDataSyncReq", value = "二清数据同步请求报文", required = true)
                                 @RequestBody ClearingHistoryDataSyncReq clearingHistoryDataSyncReq) {
        fundCoreService.clearingDataSync(clearingHistoryDataSyncReq);
    }

    @ApiOperation(value = "通用清结算数据修复")
    @PostMapping(value = "/commonFixRepayPlan")
    public void commonFixRepayPlan(@ApiParam(name = "commFixRepayPlanReq", value = "二清数据同步请求报文", required = true)
                                   @RequestBody CommFixRepayPlanReq commFixRepayPlanReq) {
        fundCoreService.commonFixRepayPlan(commFixRepayPlanReq);
    }

    /**
     * 用户批扣成功信息查询
     *
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "用户批扣成功信息查询")
    @RequestMapping(value = "/dedectDetail", method = {RequestMethod.GET})
    public DeductDetailResp queryTransLogByUid(@ApiParam(name = "bank", value = "资方名称") String bank, @ApiParam(name = "uid", value = "用户ID") String uid) {
        return fundCoreService.queryTransLogByUid(uid);
    }

    @ApiOperation(value = "资方支持的放款地域")
    @RequestMapping(value = "/getFundSupportAddress", method = RequestMethod.GET)
    public SupportAddressResp getFundSupportAddress(@ApiParam(name = "uid", value = "uid", required = true) String uid,
                                                    @ApiParam(name = "bank", value = "资方名称", required = true) String bank) throws Exception {
        return fundCoreService.getFundSupportAddress(uid, bank);
    }

    @ApiOperation(value = "获取清结算还款计划", httpMethod = "POST", response = FindRepayPlanResp.class)
    @RequestMapping(value = "/findRepayPlan", method = RequestMethod.POST)
    public FindRepayPlanResp findRepayPlan(@RequestBody FindRepayPlanReq req) {
        return fundCoreService.findRepayPlan(req);
    }

    @ApiOperation(value = "修复清结算还款计划", httpMethod = "POST", response = FixRepayPlanResp.class)
    @RequestMapping(value = "/fixRepayPlan", method = RequestMethod.POST)
    public FixRepayPlanResp fixRepayPlan(@RequestBody FixRepayPlanReq req) {
        return fundCoreService.fixRepayPlan(req);
    }

    @ApiOperation(value = "AO回购同步docking")
    @RequestMapping(value = "/syncLabelOrderInfo", method = RequestMethod.POST)
    public void syncLabelOrderInfo(@RequestBody LabelOrderInfoReq req) {
        fundCoreService.syncLabelOrderInfo(req);
    }

    @ApiOperation(value = "资方已绑卡列表查询")
    @RequestMapping(value = "/queryBindCard", method = RequestMethod.GET)
    public QueryCardDetailResp queryBindCard(@ApiParam(name = "uid", value = "用户标识", required = true) String uid,
                                             @ApiParam(name = "bank", value = "资方名称", required = true) String bank,
                                             @ApiParam(name = "assetId", value = "资金包", required = true) String assetId) {
        return fundCoreService.queryBindBank(uid, bank, assetId);
    }


    @ApiOperation(value = "协议系统查询资方LPR利率")
    @RequestMapping(value = "/queryFundLprInfo", method = RequestMethod.GET)
    public FundLprInfoResp queryFundLprInfo(@ApiParam(name = "bank", value = "资方名称", required = true) String bank) {
        return fundCoreService.queryFundLprInfo(bank);
    }

    @ApiOperation(value = "接受影像件变更", httpMethod = "POST", response = FixRepayPlanResp.class)
    @RequestMapping(value = "/receiveIdCardPhotoChange", method = RequestMethod.POST)
    public void receiveIdCardPhotoChange(@RequestBody CommFundWallReq req) {
        fundWallMessageService.receiveIdCardPhotoChange(req);
    }


    /**
     * 接受客户信息变更请求
     * 通过POST请求接收客户信息变更数据，并调用服务层进行处理。
     *
     * @param req 客户信息变更请求对象
     */
    @ApiOperation(value = "接受客户信息变更")
    @RequestMapping(value = "/receiveCustomerInfoChange", method = RequestMethod.POST)
    public void receiveCustomerInfoChange(@RequestBody CommFundWallReq req) {
        fundWallMessageService.receiveCustomerInfoChange(req);
    }

    @ApiOperation(value = "资方H5绑卡参数")
    @RequestMapping(value = "/queryBindCardViewInfo", method = RequestMethod.POST)
    public BindCardViewDto queryBindCardViewDto(@ApiParam(name = "bindCardViewDto", value = "H5绑卡结果参数", required = true)
                                                @RequestBody BindCardViewDto bindCardViewDto) {
        return fundCoreService.queryBindCardViewDto(bindCardViewDto);
    }

    @ApiOperation(value = "入账明细查询")
    @RequestMapping(value = "/incomeNotifyDetail", method = RequestMethod.GET)
    public List<IncomeNotifyDetailResp> incomeNotifyDetail(@ApiParam(name = "bizSerial", value = "业务流水号", required = true) String bizSerial,
                                                           @ApiParam(name = "bank", value = "资方名称", required = true) String bank) {
        return fundCoreService.getIncomeNotifyDetailResp(bank, bizSerial);
    }

    @ApiOperation(value = "补传文件")
    @RequestMapping(value = "/supplementaryFile", method = RequestMethod.POST)
    public void supplementaryFile(@RequestBody SupplementaryFileReq req) {
        fundCoreService.supplementaryFile(req);
    }

    @ApiOperation(value = "应结文件上传")
    @RequestMapping(value = "/getAndUploadDueSettleData", method = RequestMethod.POST)
    public void getAndUploadDueSettleData(@RequestBody DueSettlementRequest dueSettlementRequest) {
        getAndUploadDueSettlementDataService.getAndUploadDueSettlementDataToOSS(dueSettlementRequest);
    }

    /**
     * 文件处理
     *
     * @param fileOperateReq 文件操作req
     */
    @ApiOperation(value = "文件处理")
    @RequestMapping(value = "/fileOperateSummary", method = RequestMethod.POST)
    public void fileOperateSummary(@RequestBody FileOperateReq fileOperateReq) {
        fundWallMessageService.fileOperateSummary(fileOperateReq);
    }


    @ApiOperation(value = "获取权益信息")
    @RequestMapping(value = "/getEquityOrderInfo", method = RequestMethod.POST)
    public EquityOrderInfoResp getEquityOrderInfo(@RequestBody EquityOrderInfoReq equityOrderInfoReq) {
        return equityOrderService.getEquityOrderInfo(equityOrderInfoReq);
    }

    @PostMapping(value = "/receiveFileMoveNotify")
    @ApiOperation("接收文件转移通知")
    public void receiveFileMoveNotify(@RequestBody FileGwFileMoveNotifyReq notifyReq) {
        fundStandFileNotifyService.receiveFileMoveNotify(notifyReq);
    }

    /**
     * /queryCreditInfo 是先查缓存再查db
     * 从db中获取授信信息
     * @param creditInfoDto creditInfoDto
     * @return CreditInfoMsg
     */
    @ApiOperation(value = "查询授信信息")
    @RequestMapping(value = "/getCreditInfo", method = RequestMethod.POST)
    public CreditInfoMsg getCreditInfo(@ApiParam(name = "creditInfoDto", value = "授信状态查询请求报文", required = true) @RequestBody CreditInfoDto creditInfoDto) {
        return fundCoreService.getCreditInfoFromDb(creditInfoDto.getUid(), creditInfoDto.getChannel(), creditInfoDto.getAssetId());
    }

    /**
     * /queryCreditInfo 是先查缓存再查db
     * 从db中获取授信信息,先查快照表,快照表没有再找credit_info授信表
     * @param creditInfoDto creditInfoDto
     * @return CreditInfoMsg
     */
    @ApiOperation(value = "查询授信快照信息")
    @RequestMapping(value = "/getCreditInfoSnapShot", method = RequestMethod.POST)
    public CreditInfoMsg getCreditInfoSnapShot(@ApiParam(name = "creditInfoDto", value = "授信状态查询请求报文", required = true) @RequestBody CreditInfoDto creditInfoDto) {
        return fundCoreService.getCreditInfoSnapShotFromDb(creditInfoDto.getUid(), creditInfoDto.getChannel(), creditInfoDto.getAssetId());
    }

    /**
     * 按用户id和资方进行订单列表查询
     * 判断用户能否注销时使用
     */
    @ApiOperation(value = "按用户id和资方进行订单列表查询")
    @GetMapping(value = "/getUserBankStageOrderListForDeregisterCheck")
    public StageOrderListForDeregisterCheckResp getUserBankStageOrderListForDeregisterCheck(@ApiParam(name = "uid", value = "用户ID", required = true) String uid,
                                                                                            @ApiParam(name = "bank", value = "资方名称", required = true) String bank) {
        return fundCoreService.getUserBankStageOrderListForDeregisterCheck(uid);
    }


    @ApiOperation(value = "接受RE交易记录，推送小贷")
    @PostMapping(value = "/entryNotify")
    public CommonResult syncTransData(@RequestBody EntryNotifyDto entryNotifyDtos) {
        return fundCoreService.entryNotify(entryNotifyDtos);
    }

    @ApiOperation(value = "动码后置-验码接口")
    @PostMapping(value = "/verifySmsCode")
    public VerifyCodeResp verifySmsCode(@RequestBody VerifyCodeReq verifyCodeReq){
        return fundCoreService.verifySmsCode(verifyCodeReq);
    }

    @ApiOperation(value = "还款取消-配合动码后置流程使用")
    @PostMapping(value = "/repayCancel")
    public RepayCancelResp cancelRepay(@RequestBody RepayCancelReq repayCancelReq){
        return fundCoreService.cancelRepay(repayCancelReq);
    }
}
