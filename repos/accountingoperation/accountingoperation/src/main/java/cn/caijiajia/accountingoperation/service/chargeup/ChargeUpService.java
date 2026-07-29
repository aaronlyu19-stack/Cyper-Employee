package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.bo.ChargeDetailsBo;
import cn.caijiajia.accountingoperation.bo.ExternalData;
import cn.caijiajia.accountingoperation.bo.OverFlowPaymentExtendBo;
import cn.caijiajia.accountingoperation.bo.chargeup.ChargeUpConfigBo;
import cn.caijiajia.accountingoperation.bo.chargeup.ChargeUpUpdateLogExtent;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpWorkerOrderBo;
import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.StartWorkOrderResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OperatorGroupEnum;
import cn.caijiajia.accountingoperation.delegator.OaPlusFeignDelegator;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.mapper.BankTransFlowInfoMapper;
import cn.caijiajia.accountingoperation.mapper.ChargeOffWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.ChargeUpWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.proxy.ChargeUpProxy;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.bo.TransLogShortInfoBo;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.QueryTransLogReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoReq;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoResp;
import cn.caijiajia.payment.common.resp.TransLogListResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.feignclient.AccountFeignClient;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.payment.feignclient.PaymentMgrFeignClient;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.Constants.SHUHE;
import static cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService.DOCKING_DEDUCT_CHANNEL;
import static cn.caijiajia.accountingoperation.util.DateUtil.HMS;

/**
 * Date:2018/11/20
 * Time:下午1:38
 *
 * @author:lilongsheng
 */
@Service
@Slf4j
public class ChargeUpService {
    @Autowired
    private Configs configs;

    @Autowired
    @Lazy
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ExcelUtil excelUtil;

    @Autowired
    private ChargeUpPendingLogService chargeUpPendingLogService;

    @Autowired
    private ChargeUpTransLogService chargeUpTransLogService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private WorkOrderChargeOffService workOrderChargeOffService;

    @Autowired
    private ChargeUpUpdateLogService chargeUpUpdateLogService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    @Lazy
    private ChargeUpProxy chargeUpProxy;

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private ChargeUpWorkOrderMapper chargeUpWorkOrderMapper;

    @Autowired
    private ChargeOffWorkOrderMapper chargeOffWorkOrderMapper;

    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;

    @Autowired
    private ChargeOffWorkOrderSercice chargeOffWorkOrderSercice;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private OaPlusFeignDelegator oaPlusFeignDelegator;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AccountFeignClient accountFeignClient;

    @Autowired
    private BankTransFlowInfoMapper bankTransFlowInfoMapper;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private PostLoanService postLoanService;

    @Autowired
    private ChargeUpTransactionService chargeUpTransactionService;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private PaymentMgrFeignClient paymentMgrFeignClient;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private InnerssoVoFeignClientProxy innerSsoVoFeignClientProxy;

    private static final String EXCEL_NAME_PREFIX = "挂销账";

    // AINT:过滤掉银行结息,AGRD:支付渠道退票
    private static final List<String> EXCLUDE_LIST = Lists.newArrayList("FQIN", "IINT", "AINT", "AGRD");

    private final String CHARGE_UP_ID = "SYSTEM";

    private final String DEFAULT_CHANNEL = "SHUHE_CMB_ACCOUNT";

    private final String SUCCESS = "0";

    private final int MAX_AMOUNT = 200000;

    // 分行号key前缀
    private final String BANK_NO = "bankNo_";

    private static final String FLOW_STATUS = "flowStatus";

    private static final String REMARK = "remark";

    private static final String PHONE = "PHONE";

    private static final String CUSTOMER_NO = "CUSTOMER_NO";

    private static final String DEFAULT = "DEFAULT";

    /**
     * 下载模板
     *
     * @return DownloadTemplateResp
     */
    public void downloadTemplate(HttpServletResponse response) {
        List<TemplateFileBo> templateFileBos = configs.getTemplateFileBos();
        if (CollectionUtils.isNotEmpty(templateFileBos)) {
            TemplateFileBo templateFileBo = templateFileBos.get(0);
            workOrderCommonService.dealDownFile(response, templateFileBo, "");
        }
    }

    /**
     * 上传Excel文件
     *
     * @return UploadAndSaveFileResp
     */
    public UploadAndSaveFileResp uploadAndSaveFile(MultipartFile multipartFile) {
        Pair<String, List<ChargeUpPendingLog>> pair = excelUtil.dealWithAndValidExcel(multipartFile);
        List<ChargeUpPendingLog> chargeUpPendingLogs = pair.getRight();
        if (CollectionUtils.isEmpty(chargeUpPendingLogs)) {
            return null;
        }
        // 数据填充
        if (configs.getChargeUpConfigBo().isChargeUpAppendSwitch()) {
            chargeUpPendingLogs.forEach(chargeUp -> {
                if (StringUtils.isAllBlank(chargeUp.getPaymentName(), chargeUp.getPaymentAccount(), chargeUp.getAccountBank())) {
                    SearchLogForm req = new SearchLogForm();
                    req.setBizSerial(chargeUp.getBankSerial());
                    req.setTransType(TransType.USER_PAY);
                    TransLogResp resp = paymentFeignClient.searchLogV2(req);
                    if (resp == null || StringUtils.isAnyBlank(resp.getName(), resp.getBankName(), resp.getCardNo())) {
                        log.error("挂账流水对应payment扣款记录不存在或部分字段缺失:{}", JSON.toJSONString(chargeUp));
                        throw new CjjServerException(999, "挂账流水对应payment扣款记录不存在或部分字段缺失:" + chargeUp.getBankSerial());
                    }
                    if (resp != null) {
                        Long amt = resp.getAmount() != null ? resp.getAmount() : 0L;
                        Long transAmt = chargeUp.getTransAmount().longValue();
                        if (transAmt.compareTo(amt) > 0) {
                            log.error("流水号:{},查询PAYMENT转账记录:{}", chargeUp.getBankSerial(), JSON.toJSONString(resp));
                            throw new CjjServerException(999, "流水号:" + chargeUp.getBankSerial() + "的转账金额大于记录金额");
                        }
                    }
                    chargeUp.setPaymentName(resp.getName());
                    chargeUp.setPaymentAccount(resp.getCardNo());
                    chargeUp.setAccountBank(resp.getBankName());
                }
            });
        }
        String bizSerial = chargeUpPendingLogService.saveChargeUpPendingLog(chargeUpPendingLogs);
        return UploadAndSaveFileResp.builder().bizSerial(bizSerial).promptMessage(pair.getLeft()).build();
    }

    /**
     * 选择删除挂账数据
     *
     * @param deleteRecordReq
     */
    public void deleteRecord(DeleteRecordReq deleteRecordReq) {
        chargeUpPendingLogService.deleteByBankSerial(deleteRecordReq.getBankSerials(), deleteRecordReq.getBizSerial());
    }

    /**
     * 取消本批次挂账操作
     *
     * @param cancelChargeUpReq
     */
    public void cancelChargeUp(CancelChargeUpReq cancelChargeUpReq) {
        chargeUpPendingLogService.deleteByBizSerial(cancelChargeUpReq.getBizSerial());
    }

    /**
     * 分页获取临时挂账表数据
     *
     * @param getPendingByPageReq
     * @return
     */
    public GetPendingByPageResp getPendingByPage(GetPendingByPageReq getPendingByPageReq) {
        return chargeUpPendingLogService.getChargeUpPendingLogByPage(getPendingByPageReq);
    }

    /**
     * 挂账操作
     *
     * @param confirmChargeUpReq
     */
    @Transactional(transactionManager = "transactionManager0")
    public void startChargeUpWorkOrder(ConfirmChargeUpReq confirmChargeUpReq) {
        List<ChargeUpPendingLog> chargeUpPendingLogs = chargeUpPendingLogService.getChargeUpPendingLog(confirmChargeUpReq.getBizSerial());
        checkChargeUpData(chargeUpPendingLogs, confirmChargeUpReq);
        Integer insert = chargeUpTransLogService.saveChargeUpTransLog(confirmChargeUpReq, chargeUpPendingLogs);
        if (!Integer.valueOf(chargeUpPendingLogs.size()).equals(insert)) {
            Checker.throwClientException("挂帐插入的数据和原数据有差异！");
        }
        long totalAmount = chargeUpPendingLogs.stream().mapToLong(ChargeUpPendingLog::getTransAmount).sum();
        confirmChargeUpReq.setChargeUpCount(insert);
        confirmChargeUpReq.setChargeUpTotalAmount(totalAmount);

        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.CHARGE_UP);
        // 发起bpm
        ProcessInstanceResp processInstanceResp = flowplusRpcService.startChargeUpWorkOrder(workOrderNo, confirmChargeUpReq);
        String taskNo = processInstanceResp.getOrderNo();
        // 创建工单
        ChargeUpWorkOrder chargeUpWorkOrder = new ChargeUpWorkOrder();
        chargeUpWorkOrder.setWorkOrderNo(workOrderNo);
        chargeUpWorkOrder.setTaskNo(taskNo);
        chargeUpWorkOrder.setBizSerial(confirmChargeUpReq.getBizSerial());
        chargeUpWorkOrder.setChargeUpChannel(confirmChargeUpReq.getChannel());
        chargeUpWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        chargeUpWorkOrder.setOperator(confirmChargeUpReq.getOperator());
        chargeUpWorkOrder.setOperateDate(new Date());
        chargeUpWorkOrder.setChargeUpCount(insert);
        chargeUpWorkOrder.setChargeUpTotalAmount(totalAmount);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("attachmentNos", confirmChargeUpReq.getAttachmentNos());
        chargeUpWorkOrder.setExtend(JSON.toJSONString(jsonObject));
        chargeUpWorkOrderMapper.insertSelective(chargeUpWorkOrder);
    }

    public void checkChargeUpData(List<ChargeUpPendingLog> pendingLogs, ConfirmChargeUpReq confirmChargeUpReq) {
        if (CollectionUtils.isEmpty(pendingLogs)) {
            log.warn("没有发现要挂账数据，请核实！{}", confirmChargeUpReq.getBizSerial());
            Checker.throwClientException("没有发现要挂账数据，请核实！");
        }
        long count = pendingLogs.stream().filter(c -> !ChargeUpStatusEnum.PREPARING.name().equals(c.getStatus())).count();
        if (count > 0) {
            Checker.throwClientException("本次上传的挂账数据中存在校验不合规的数据,请处理完成后再提交工单!");
        }
        // 校验是否存在已经挂帐的记录
        List<String> bankSerials = pendingLogs.stream().map(ChargeUpPendingLog::getBankSerial).collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.getOverFlowPayment(bankSerials);
        if (CollectionUtils.isNotEmpty(overFlowPayments)) {
            log.warn("该笔银行流水已被挂过帐！请核对！{}", bankSerials.get(0));
            Checker.throwClientException(bankSerials.get(0) + "该笔银行流水已被挂过帐！请核对！");
        }
        if (DEFAULT_CHANNEL.equals(confirmChargeUpReq.getChannel())) {
            bankSerials.forEach(b -> {
                Checker.checkAndThrowException(b.length() != 15, "渠道选为招行(0402)_数禾时，所有上传的流水号的长度必须为15位");
            });
        }
    }

    public ReviewChargeUpDataResp reviewChargeUpData(ReviewChargeUpDataReq reviewChargeUpDataReq) {
        // 查询工单
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andTaskNoEqualTo(reviewChargeUpDataReq.getWorkOrderNo());
        List<ChargeUpWorkOrder> chargeUpWorkOrders = chargeUpWorkOrderMapper.selectByExample(workOrderExample);
        if (CollectionUtils.isEmpty(chargeUpWorkOrders)) {
            log.warn("没有找到当前挂账工单:", reviewChargeUpDataReq.getWorkOrderNo());
            Checker.throwClientException("没有找到当前挂账工单,请核对！");
        }
        ChargeUpWorkOrder chargeUpWorkOrder = chargeUpWorkOrders.get(0);
        if (!WorkOrderStatusEnum.APPROVING.name().equals(chargeUpWorkOrder.getStatus())) {
            log.warn("当前工单状态发生变化,可能已被处理,请核对！{}", reviewChargeUpDataReq.getWorkOrderNo());
            Checker.throwClientException("当前工单状态发生变化,可能已被处理,请核对！");
        }
        // 查询
        List<ChargeUpPendingLog> pendingLogs = chargeUpPendingLogService.getChargeUpPendingLog(reviewChargeUpDataReq.getBizSerial());
        if (CollectionUtils.isEmpty(pendingLogs)) {
            log.warn("没有发现复核人上传的挂账数据，请上传数据！{}", reviewChargeUpDataReq.getBizSerial());
            Checker.throwClientException("没有发现复核人上传的挂账数据,请上传数据！");
        }
        long count = pendingLogs.stream().filter(c -> !ChargeUpStatusEnum.PREPARING.name().equals(c.getStatus())).count();
        if (count > 0) {
            Checker.throwClientException("本次上传的挂账数据中存在校验不合规的数据,请处理完成后再进行复核!");
        }
        // 查询发单人上传挂帐记录
        List<ChargeUpTransLog> transLogs = chargeUpTransLogService.getChargeUpTransLogByBizSerial(chargeUpWorkOrder.getBizSerial());
        // 进行数据复核
        if (CollectionUtils.isEmpty(transLogs)) {
            Checker.throwClientException("没有发现发单人上传的挂帐数据,请踢腿！");
        }
        Map<String, ChargeUpPendingLog> pendingCollect = pendingLogs.stream().collect(Collectors.toMap(ChargeUpPendingLog::getBankSerial, Function.identity()));
        Map<String, ChargeUpTransLog> transCollect = transLogs.stream().collect(Collectors.toMap(ChargeUpTransLog::getBankSerial, Function.identity()));
        Map<String, String> differentMap = new HashMap<>();
        AtomicInteger sameCount = new AtomicInteger();
        transCollect.forEach((k, v) -> {
            ChargeUpPendingLog chargeUpPendingLogs = pendingCollect.get(k);
            if (chargeUpPendingLogs != null) {
                pendingCollect.remove(k);
                // 进行比较
                if (reviewChargeUpData(v, chargeUpPendingLogs)) {
                    differentMap.put(k, "流水号一致,其他信息不一致");
                } else {
                    sameCount.getAndIncrement();
                }
            } else {
                differentMap.put(k, "复核无此流水");
            }
        });
        pendingCollect.forEach((k, v) -> differentMap.put(k, "挂帐无此流水"));

        ChargeUpWorkOrder chargeUpWorkOrder2 = new ChargeUpWorkOrder();
        chargeUpWorkOrder2.setApproveBizSerial(reviewChargeUpDataReq.getBizSerial());
        chargeUpWorkOrder2.setDifferentCount(differentMap.size());
        chargeUpWorkOrder2.setSameCount(sameCount.get());
        chargeUpWorkOrderMapper.updateByExampleSelective(chargeUpWorkOrder2, workOrderExample);

        ReviewChargeUpDataResp dataResp = ReviewChargeUpDataResp.builder().differentCount(differentMap.size())
                .sameCount(sameCount.get()).differentMap(differentMap).build();

        return dataResp;
    }

    public void bpmWorkOrderCheck(ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        ChargeUpWorkOrder chargeUpWorkOrder = queryChargeUpWorkOrder(bpmWorkOrderApproveReq.getWorkOrderNo());
        Checker.checkAndThrowException(StringUtils.isBlank(chargeUpWorkOrder.getApproveBizSerial()), "请先进行复核挂帐");
        Checker.checkAndThrowException(Objects.nonNull(chargeUpWorkOrder.getDifferentCount()) && chargeUpWorkOrder.getDifferentCount() > 0, "复核结果存在差异，请重新发单或复核");
    }

    private ChargeUpWorkOrder queryChargeUpWorkOrder(String taskNo) {
        // 查询工单
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andTaskNoEqualTo(taskNo);
        List<ChargeUpWorkOrder> chargeUpWorkOrders = chargeUpWorkOrderMapper.selectByExample(workOrderExample);
        if (CollectionUtils.isEmpty(chargeUpWorkOrders)) {
            log.warn("没有找到当前挂账工单:", taskNo);
            Checker.throwClientException("没有找到当前挂账工单,请核对！");
        }
        ChargeUpWorkOrder chargeUpWorkOrder = chargeUpWorkOrders.get(0);
        if (!WorkOrderStatusEnum.APPROVING.name().equals(chargeUpWorkOrder.getStatus())) {
            log.warn("当前工单状态发生变化,可能已被处理,请核对！{}", taskNo);
            Checker.throwClientException("当前工单状态发生变化,可能已被处理,请核对！");
        }
        return chargeUpWorkOrder;
    }

    private boolean reviewChargeUpData(ChargeUpTransLog transLog, ChargeUpPendingLog pendingLogs) {
        if (!transLog.getTransDate().equals(pendingLogs.getTransDate())) {
            return true;
        }
        if (!transLog.getTransAmount().equals(pendingLogs.getTransAmount())) {
            return true;
        }
        return isEqual(transLog.getAbstr(), pendingLogs.getAbstr()) || isEqual(transLog.getPaymentName(), pendingLogs.getPaymentName()) ||
                isEqual(transLog.getPaymentAccount(), pendingLogs.getPaymentAccount()) || isEqual(transLog.getAccountBank(), pendingLogs.getAccountBank());
    }

    private boolean isEqual(String s1, String s2) {
        if (StringUtils.isAllBlank(s1, s2)) {
            return false;
        }
        if (StringUtils.isAnyBlank(s1, s2)) {
            return true;
        }
        if (s1.equals(s2)) {
            return false;
        }
        return true;
    }


    private boolean checkFailStatus(ConfirmChargeUpResp confirmChargeUpResp, Map<String, Integer> stringIntegerMap) {
        if (stringIntegerMap.get(ChargeUpConstants.FAIL_NAME) > 0) {
            confirmChargeUpResp.setStringIntegerMap(stringIntegerMap);
            return true;
        }
        return false;
    }

    private void checkEmptySize(Map<String, Integer> stringIntegerMap) {
        if (stringIntegerMap.get(ChargeUpConstants.SUCCESS_NAME) == 0 && stringIntegerMap.get(ChargeUpConstants.FAIL_NAME) == 0) {
            throw new CjjClientException(ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_CODE, ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_MESSAGE);
        }
    }

    /**
     * 挂销账明细查询
     *
     * @param getChargeDetailsReq
     * @return
     */
    public GetChargeDetailsResp getChargeDetails(GetChargeDetailsReq getChargeDetailsReq, boolean mask, boolean isChargeSuccess, boolean maskCardNo) {
        checkGetChargeDetailsReq(getChargeDetailsReq);
        GetChargeDetailsResp getChargeDetailsResp = new GetChargeDetailsResp();
        ChargeDetailsBo chargeDetailsBo = overFlowPaymentService.getChargeDetails(getChargeDetailsReq, isChargeSuccess);
        setChargeDetailsResp(chargeDetailsBo, getChargeDetailsResp);
        if (mask) {
            buildTuominResp(getChargeDetailsResp, maskCardNo);
        }
        // 当前操作人所在部门
        String userOrg = manualDeductCommonService.getUserOrg(ReqTypeEnum.CHARGE_UP);
        getChargeDetailsResp.setOperatorGroup(userOrg);
        return getChargeDetailsResp;
    }

    private void buildTuominResp(GetChargeDetailsResp getChargeDetailsResp, boolean maskCardNo) {
        if (Objects.isNull(getChargeDetailsResp) || CollectionUtils.isEmpty(getChargeDetailsResp.getChargeDetailsResps())) {
            return;
        }
        List<ChargeDetailsResp> chargeDetailsResps = getChargeDetailsResp.getChargeDetailsResps();
        chargeDetailsResps.forEach(v -> {
            String targetCardNo = workOrderCommonService.desensitization(v.getPaymentAccount(), TuominEnum.CARD_NO);
            String matchRemark = PhoneNumUtil.isPhone(v.getMatchRemark())
                    ? workOrderCommonService.desensitization(v.getMatchRemark(), TuominEnum.MOBILE)
                    : v.getMatchRemark();
            v.setMatchRemark(null);
            if (StringUtils.isNotBlank(targetCardNo)) {
                v.setPaymentAccountMask(targetCardNo);
                if (maskCardNo) {
                    v.setPaymentAccount(targetCardNo);
                }
            }
            if (StringUtils.isNotBlank(matchRemark)) {
                v.setMatchRemarkMask(matchRemark);
            }
            if (v.getTransAmount().compareTo(v.getOverFlowAmount()) > 0) {
                v.setAbstr(workOrderCommonService.maskPhone(v.getAbstr()));
            }
        });
        getChargeDetailsResp.setChargeDetailsResps(chargeDetailsResps);
    }

    private void setChargeDetailsResp(ChargeDetailsBo chargeDetailsBo, GetChargeDetailsResp getChargeDetailsResp) {
        List<ChargeDetailsResp> chargeDetailsResps = Lists.newArrayList();
        for (OverFlowPayment overFlowPayment : chargeDetailsBo.getOverFlowPayments()) {
            ChargeDetailsResp chargeDetailsResp = new ChargeDetailsResp();
            BeanUtils.copyProperties(overFlowPayment, chargeDetailsResp);
            setRespProperties(overFlowPayment, chargeDetailsResp);
            OverFlowPaymentExtendBo overFlowPaymentExtendBo = Optional.ofNullable(overFlowPayment.getExtend()).map(e -> JSON.parseObject(e, OverFlowPaymentExtendBo.class)).orElse(new OverFlowPaymentExtendBo());
            enhanceEditChargeUpInfoBo(chargeDetailsResp, overFlowPaymentExtendBo);
            chargeDetailsResps.add(chargeDetailsResp);
        }
        getChargeDetailsResp.setChargeDetailsResps(chargeDetailsResps);
        getChargeDetailsResp.setTotalEnterAmount(chargeDetailsBo.getTotalEnterAmount());
        getChargeDetailsResp.setTotalRefundAmount(chargeDetailsBo.getTotalRefundAmount());
        getChargeDetailsResp.setTotalTransAmount(chargeDetailsBo.getTotalTransAmount());
        getChargeDetailsResp.setTotalOverFlowAmount(chargeDetailsBo.getTotalOverFlowAmount());
        getChargeDetailsResp.setTotalSize(chargeDetailsBo.getTotalSize());
    }

    private void setRespProperties(OverFlowPayment overFlowPayment, ChargeDetailsResp chargeDetailsResp) {
        Date transDate = overFlowPayment.getTransDate();
        String transDateStr = null;
        String transTimeStr = null;
        if (transDate != null) {
            LocalDate localDate = DateTransUtil.dateToLocalDate(transDate);
            transDateStr = DateTransUtil.localDateToString(localDate, ChargeUpConstants.FORMAT_DATE);
            LocalTime localTime = DateTransUtil.dateToLocalTime(transDate);
            transTimeStr = DateTransUtil.localTimeToString(localTime, ChargeUpConstants.FORMAT_TIME);
        }

        Date chargeUpDate = overFlowPayment.getChargeUpDate();
        String chargeUpDateStr = null;
        if (chargeUpDate != null) {
            LocalDate chargeUpdate = DateTransUtil.dateToLocalDate(chargeUpDate);
            chargeUpDateStr = DateTransUtil.localDateToString(chargeUpdate, ChargeUpConstants.FORMAT_DATE);
        }
        Date chargeOffDate = overFlowPayment.getChargeOffDate();
        String chargeOffDateStr = null;
        if (chargeOffDate != null) {
            LocalDate chargeOffLocalDate = DateTransUtil.dateToLocalDate(chargeOffDate);
            chargeOffDateStr = DateTransUtil.localDateToString(chargeOffLocalDate, ChargeUpConstants.FORMAT_DATE);
        }
        chargeDetailsResp.setTransDate(transDateStr);
        chargeDetailsResp.setTransTime(transTimeStr);
        chargeDetailsResp.setChargeUpDate(chargeUpDateStr);
        chargeDetailsResp.setChargeOffDate(chargeOffDateStr);
        chargeDetailsResp.setTransSerial(excelUtil.getUuid());
    }

    private void checkGetChargeDetailsReq(GetChargeDetailsReq req) {
        StringBuilder sb = new StringBuilder();
        String chargeOffDateStart = req.getChargeOffDateStart();
        String chargeOffDateEnd = req.getChargeOffDateEnd();
        String chargeUpDateStart = req.getChargeUpDateStart();
        String chargeUpDateEnd = req.getChargeUpDateEnd();
        String transDateStart = req.getTransDateStart();
        String transDateEnd = req.getTransDateEnd();
        if (StringUtils.isNotEmpty(chargeOffDateStart) && StringUtils.isEmpty(chargeOffDateEnd)) {
            throw new CjjClientException(ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_MESSAGE);
        }
        if (StringUtils.isNotEmpty(chargeUpDateStart) && StringUtils.isEmpty(chargeUpDateEnd)) {
            throw new CjjClientException(ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_MESSAGE);
        }
        if (StringUtils.isNotEmpty(transDateStart) && StringUtils.isEmpty(transDateEnd)) {
            throw new CjjClientException(ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_MESSAGE);
        }

        if (req.getMinOverAmount() != null && req.getMaxOverAmount() != null) {
            Checker.checkAndThrowException(req.getMinOverAmount() > req.getMaxOverAmount(), "溢缴款最大值不能小于最小值！");
        }
        if (StringUtils.isAllBlank(chargeOffDateStart, chargeUpDateStart, transDateStart)) {
            throw new CjjClientException(ChargeUpConstants.DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.DATE_NOT_ALL_EMPTY_MESSAGE);
        }
        // 走新的方法
        if (configs.getChargeUpConfigBo().isOpen()) {
            if (req.getSearchModel() == SearchModel.EXACT) {
                boolean allBlank = StringUtils.isAllBlank(req.getBankSerial(), req.getPaymentName(), req.getPaymentAccount(), req.getAbstr(), req.getUid());
                Checker.checkAndThrowException(allBlank, "筛选条件其一必填：流水号、付方姓名、付方名称、摘要、客户UID");
            }
        }

    }

    /**
     * 根据网银流水获取挂账退款工单类型
     *
     * @param bankSerials
     * @return
     */
    public GetChargeRefundClazzResp queryChargeRefundClazz(List<String> bankSerials) {
        GetChargeRefundClazzResp resp = new GetChargeRefundClazzResp();
        List<String> accounts = getPublicRepayAccounts();
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.getOverFlowPayment(bankSerials);
        // 校验流水是否被冻结
        validateFlowFreeze(overFlowPayments);
        if (CollectionUtils.isNotEmpty(overFlowPayments)) {
            boolean allMatch = overFlowPayments.stream().allMatch(overFlowPayment -> accounts.contains(overFlowPayment.getChannel()));
            boolean allNotMatch = overFlowPayments.stream().allMatch(overFlowPayment -> !accounts.contains(overFlowPayment.getChannel()));
            if (allMatch) {
                resp.setRefundClazz(RefundClazzEnum.REFUND_NORMAL.name());
            } else if (allNotMatch) {
                resp.setRefundClazz(RefundClazzEnum.REFUND_EXC.name());
            } else {
                throw new CjjClientException(ErrorCodeMsgEnum.REFUND_ACCOUNT_MULIT_ERROR.getCode(), ErrorCodeMsgEnum.REFUND_ACCOUNT_MULIT_ERROR.getDesc());
            }
        }

        if (RefundClazzEnum.REFUND_NORMAL.name().equals(resp.getRefundClazz())) {
            // 单渠道校验,只能选同渠道流水
            validateSingleChannel(overFlowPayments);
            // 正常还款校验他人代还校验
            buildOtherPayResp(resp, overFlowPayments);
        }
        return resp;
    }

    /**
     * 校验他人代还
     * 转账人为空 || 名称不一致 为他人
     *
     * @param overFlowPayments
     */
    private GetChargeRefundClazzResp buildOtherPayResp(GetChargeRefundClazzResp resp, List<OverFlowPayment> overFlowPayments) {
        Map<String, UserApplyInfoResp> uidInfoMap = getUidInfoMap(overFlowPayments);
        boolean isOtherPay = overFlowPayments.stream().anyMatch(flow -> {
            UserApplyInfoResp userInfo = uidInfoMap.get(flow.getRepayUid());
            return !isSelfRepay(userInfo, flow);
        });
        if (isOtherPay) {
            resp.setCode(ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_OTHER_PAY_ERROR.getCode());
            resp.setDesc(ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_OTHER_PAY_ERROR.getDesc());
            resp.setResonCode(RefundChargeUpSecondReasonType.REFUND_NORMAL_OTHER_PAY.name());
            resp.setRefundReson(RefundChargeUpSecondReasonType.REFUND_NORMAL_OTHER_PAY.getDesc());
        }
        return resp;
    }

    /**
     * 获取摘要用户信息
     *
     * @param overFlowPayments
     * @return
     */
    private Map<String, UserApplyInfoResp> getUidInfoMap(List<OverFlowPayment> overFlowPayments) {
        Map<String, UserApplyInfoResp> uidInfoMap = new HashMap<>();
        List<String> repayUids = overFlowPayments.stream().filter(f -> StringUtils.isNotEmpty(f.getRepayUid())).map(OverFlowPayment::getRepayUid).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(repayUids)) {
            for (String repayUid : repayUids) {
                UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonasInfo(repayUid);
                if (userInfo != null) {
                    uidInfoMap.put(repayUid, userInfo);
                }
            }
        }
        return uidInfoMap;
    }

    /**
     * 是否本人还款
     *
     * @param userInfo
     * @param overFlowPayment
     * @return
     * @return
     */
    public boolean isSelfRepayOld(UserApplyInfoResp userInfo, OverFlowPayment overFlowPayment) {
        String abstr = overFlowPayment.getAbstr();
        String paymentName = overFlowPayment.getPaymentName();
        // 摘要中名称匹配,为本人
        if (StringUtils.isNotEmpty(abstr) && StringUtils.isNotEmpty(paymentName)) {
            boolean isSelf = abstr.contains(paymentName);
            if (isSelf) {
                return true;
            }
        }
        // 用户名称匹配,为本人
        if (userInfo != null) {
            if (StringUtils.isEmpty(userInfo.getName()) || StringUtils.isEmpty(paymentName)) {
                return false;
            }
            return Objects.equals(userInfo.getName(), paymentName);
        }
        return false;
    }

    /**
     * 是否本人还款
     *
     * @param userInfo        userInfo
     * @param overFlowPayment overFlowPayment
     * @return 是否本人还款
     */
    public boolean isSelfRepay(UserApplyInfoResp userInfo, OverFlowPayment overFlowPayment) {
        boolean flag = configs.getRepayReserveConfigBo().isSelfRepayNew();
        if (flag) {
            return isSelfRepayNew(userInfo, overFlowPayment);
        }
        return isSelfRepayOld(userInfo, overFlowPayment);
    }

    /**
     * 是否本人还款
     *
     * @param userInfo        userInfo
     * @param overFlowPayment overFlowPayment
     * @return 是否本人还款
     */
    public boolean isSelfRepayNew(UserApplyInfoResp userInfo, OverFlowPayment overFlowPayment) {
        String abstr = overFlowPayment.getAbstr();
        String paymentName = overFlowPayment.getPaymentName();
        String repayUid = overFlowPayment.getRepayUid();
        String uid = Optional.ofNullable(userInfo).map(UserApplyInfoResp::getUid).orElse(null);
        // 利用paymentName校验
        if (StringUtils.isNotBlank(paymentName)) {
            // 摘要中名称匹配,为本人
            if (StringUtils.isNotEmpty(abstr) && abstr.contains(paymentName)) {
                return true;
            }
            //  paymentName包含用户名称
            if (userInfo != null) {
                String userInfoName = userInfo.getName();
                if (StringUtils.isNotBlank(userInfoName) && paymentName.contains(userInfoName)) {
                    return true;
                }
            }
        }
        // 利用repayUid, uid来考验
        if (StringUtils.isNoneBlank(repayUid, uid) && checkPaymentName(paymentName) && (StringUtils.equals(repayUid, uid))) {
            return true;
        }
        return false;
    }

    private boolean checkPaymentName(String paymentName) {
        return ((StringUtils.isBlank(paymentName) || paymentName.contains("财付通") || paymentName.contains("支付宝")));
    }


    /**
     * 校验是否包含冻结溢缴款
     *
     * @param overFlowPayments
     */
    private void validateFlowFreeze(List<OverFlowPayment> overFlowPayments) {
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        List<String> freezeFlows = overFlowPayments.stream().filter(flow -> StringUtils.isNotEmpty(flow.getFlowStatus()) && controlTypes.contains(flow.getFlowStatus())).map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(freezeFlows)) {
            throw new CjjClientException(ErrorCodeMsgEnum.REFUND_FLOW_CONTAINS_FREZZE_ERROR.getCode(), String.format(ErrorCodeMsgEnum.REFUND_FLOW_CONTAINS_FREZZE_ERROR.getDesc(), JSON.toJSONString(freezeFlows)));
        }
    }

    /**
     * 单渠道校验
     *
     * @param overFlowPayments
     */
    private void validateSingleChannel(List<OverFlowPayment> overFlowPayments) {
        long channels = overFlowPayments.stream().map(OverFlowPayment::getChannel).distinct().count();
        if (channels > 1) {
            throw new CjjClientException(ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_MULIT_CHANNEL_ERROR.getCode(), ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_MULIT_CHANNEL_ERROR.getDesc());
        }
    }

    /**
     * 获取对公账户
     *
     * @return list
     */
    public List<String> getPublicRepayAccounts() {
        List<String> accounts = new ArrayList<>();
        JSONObject chargeConfigs = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        Map<String, Object> shuhe = chargeConfigs.getJSONObject(Constants.SHUHE_UPPER_CASE);
        for (Map.Entry<String, Object> entry : shuhe.entrySet()) {
            JSONObject obj = JSONObject.parseObject(JSON.toJSONString(entry.getValue()));
            String acctType = obj.getString(Constants.ACCT_TYPE);
            if (StringUtils.isNotEmpty(acctType) && Constants.ACCOUNT_PUBLIC.equals(acctType)) {
                accounts.add(entry.getKey());
            }
        }
        return accounts;
    }

    /**
     * 挂销账汇总查询
     *
     * @param req
     * @return
     */
    public GetChargeSummaryResp getChargeSummary(GetChargeSummaryReq req) {
        GetChargeSummaryResp getChargeSummaryResp = new GetChargeSummaryResp();
        overFlowPaymentService.getSummaryInfo(req, getChargeSummaryResp);
        chargeOffTransLogService.getSummaryInfo(req, getChargeSummaryResp);
        return getChargeSummaryResp;
    }

    public GetWorkOrderResp getWorkOrderAmount(String workNo) {
        GetWorkOrderResp resp = new GetWorkOrderResp();
        if (StringUtils.isNotEmpty(workNo)) {
            // 先从销账记录表中获取工单可利用额度
            workOrderChargeOffService.getWorkOrderAmount(workNo, resp);
            if (resp.getWorkAmount() == null) {
                // 获取工单额度
                Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(workNo, Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()));
                if (Objects.nonNull(offlineRepayWorkOrderService.selectByWorkOrderNo(workNo))) {
                    resp.setWorkAmount(repaymentTotal);
                    resp.setAmount(repaymentTotal);
                } else {
                    log.warn("工单号不存在，请检查数据：workOrderNo:{}", workNo);
                    throw new CjjClientException(12104, "工单号不存在，请检查数据");
                }
            }
            return resp;
        }
        return null;
    }

    public GetChargeUpTypeResp getChargeUpType(String chargeUpType) {
        return null;
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class)
    public void confirmChargeOff(ConfirmChargeOffReq req) {
        checkRefundAmount(req);
        chargeOffTransLogService.checkTransSerial(req);
        overFlowPaymentService.checkRefundChargeOff(req);
        overFlowPaymentService.updateStatus(req.getBankSerial(), ChargeUpStatusEnum.CHARGING_UP.name(),
                ChargeUpStatusEnum.CHARGE_OFF_DOING.name());


        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.CHARGE_OFF);

        try {
            ProcessInstanceResp resp = flowplusRpcService.startManualChargeOffProcess(workOrderNo, req);
            workOrderNo = resp.getOrderNo();
        } catch (Exception e) {
            throw new CjjClientException(12001, "调用销账工单系统异常，请稍后重新发单", e);
        }

        req.setWorkNo(workOrderNo);
        chargeOffWorkOrderSercice.initChargeOffWorkOrder(req);
    }

    private void checkRefundAmount(ConfirmChargeOffReq req) {
        if ("REFUND".equals(req.getChargeOffType()) &&
                req.getOverFlowAmount().intValue() != req.getChargeOffAmount().intValue()) {
            throw new CjjClientException(ChargeUpConstants.REFUND_NOT_EQUAL_OVERFLOW_AMOUNT_CODE, ChargeUpConstants.REFUND_NOT_EQUAL_OVERFLOW_AMOUNT_MESSAGE);
        }
    }

    /**
     * 查看销账日志
     *
     * @param getChargeOffLogsReq
     * @return
     */
    public List<GetChargeOffLogsResp> getChargeOffLogs(GetChargeOffLogsReq getChargeOffLogsReq) {
        return chargeOffTransLogService.getChargeOffLogs(getChargeOffLogsReq);
    }

    /**
     * 单笔挂账
     *
     * @param singleChargeUpReq
     */
    @Transactional(transactionManager = "transactionManager0")
    public void singleChargeUp(SingleChargeUpReq singleChargeUpReq, ChargeSubTypeEnum chargeSubTypeEnum) {
        checkBankSerial(singleChargeUpReq.getBankSerial());
        try {
            chargeUpTransLogService.saveChargeUpTransLog(singleChargeUpReq);
            overFlowPaymentService.saveOverFlowPayment(singleChargeUpReq, chargeSubTypeEnum);
        } catch (DuplicateKeyException e) {
            log.warn("该工单号已被挂账处理，请查询workOrderNo:{}");
            throw new CjjClientException(12301, "该工单号已被挂账处理，请查询");
        }

    }

    private void checkBankSerial(String bankSerial) {
        List<String> existBankSerials = overFlowPaymentService.checkBankSerial(Arrays.asList(bankSerial));
        if (CollectionUtils.isNotEmpty(existBankSerials)) {
            throw new CjjClientException(12001, "挂账记录已存在，请核对信息");
        }
    }

    /**
     * 挂账查询
     *
     * @param chargeUpLogsReq
     * @return
     */
    public ChargeUpLogsResp chargeUpLogs(ChargeUpLogsReq chargeUpLogsReq) {
        checkAllParamNotNull(chargeUpLogsReq);
        ChargeUpLogsResp resp = overFlowPaymentService.queryOverFlowPayment(chargeUpLogsReq);
        if (resp.getChargeUpInfoBos() != null) {
            resp.getChargeUpInfoBos().forEach(charge -> {
                if (charge.getTransAmount().compareTo(charge.getOverFlowAmount()) > 0) {
                    charge.setAbstr(workOrderCommonService.maskPhone(charge.getAbstr()));
                }
            });
        }
        return resp;
    }

    /**
     * 校验所有参数非空
     *
     * @param chargeUpLogsReq
     */
    public void checkAllParamNotNull(ChargeUpLogsReq chargeUpLogsReq) {
        if (StringUtils.isEmpty(chargeUpLogsReq.getAbstr())
                && StringUtils.isEmpty(chargeUpLogsReq.getBankSerial())
                && StringUtils.isEmpty(chargeUpLogsReq.getChannel())
                && StringUtils.isEmpty(chargeUpLogsReq.getRemark())
                && StringUtils.isEmpty(chargeUpLogsReq.getPaymentAccount())
                && StringUtils.isEmpty(chargeUpLogsReq.getPaymentName())
                && StringUtils.isEmpty(chargeUpLogsReq.getTransDateEnd())
                && StringUtils.isEmpty(chargeUpLogsReq.getTransDateStart())
                && chargeUpLogsReq.getTransAmountFrom() == null
                && chargeUpLogsReq.getTransAmountTo() == null) {
            throw new CjjClientException(12004, "请至少输入一个查询条件");
        }
    }

    /**
     * 修改挂账记录
     *
     * @param editChargeUpRecordReqBO
     */
    /**
     * @param editChargeUpRecordReq req
     * @return resp
     */
    // @Transactional(transactionManager = "transactionManager0")
    public StartWorkOrderResp editChargeUpRecordFlow(EditChargeUpRecordReq editChargeUpRecordReq) {
        // 走新的方法
        if (configs.getChargeUpConfigBo().isOpen()) {
            return editChargeUpRecordNewWithWorkerOrder(editChargeUpRecordReq);
        }
        // 走老的方法
        editChargeUpRecordNew(editChargeUpRecordReq);
        return null;
    }

    /**
     * 修改挂账记录(新)
     *
     * @param editChargeUpRecordReq req
     */
    public void editChargeUpRecordNew(EditChargeUpRecordReq editChargeUpRecordReq) {
        log.info("走新方法，【挂账记录修改】挂账记录修改接口调用，请求参数：{}", editChargeUpRecordReq);
        OverFlowPayment overFlowPayment = overFlowPaymentService.getOverFlowPaymentByBankSerial(editChargeUpRecordReq.getBankSerial());
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = getEditChargeUpRecordReqBO(editChargeUpRecordReq);
        // 校验
        handleByScene(editChargeUpRecordReqBO, overFlowPayment);
        // 修改挂账操作日志的生成和插入
        chargeUpTransactionService.startEditChargeUpRecordInfo(editChargeUpRecordReqBO);
    }

    /**
     * 修改挂账记录(新)
     *
     * @param editChargeUpRecordReq 请求体
     * @return StartWorkOrderResp
     */
    public StartWorkOrderResp editChargeUpRecordNewWithWorkerOrder(EditChargeUpRecordReq editChargeUpRecordReq) {
        log.info("走新方法，【挂账记录修改】挂账记录修改接口调用，请求参数：{}", editChargeUpRecordReq);
        String redisKey = String.format(Constants.CHARGE_UP_UPDATE_KEY, editChargeUpRecordReq.getBankSerial());
        StartWorkOrderResp startWorkOrderResp = new StartWorkOrderResp();
        distributedLock.lock(redisKey);
        try {
            EditChargeUpRecordReqBO editChargeUpRecordReqBO = getEditChargeUpRecordReqBO(editChargeUpRecordReq);
            OverFlowPayment overFlowPayment = overFlowPaymentService.getOverFlowPaymentByBankSerial(editChargeUpRecordReqBO.getBankSerial());
            //校验流水备注
            checkMatchRemark(editChargeUpRecordReqBO, overFlowPayment);
            // 校验
            handleByScene(editChargeUpRecordReqBO, overFlowPayment);
            // 工单信息组装
            EditChargeUpWorkerOrderBo editChargeUpRecordBo = convertEditChargeUpRecordReq(editChargeUpRecordReqBO, overFlowPayment);
            // 锁单
            overFlowPaymentService.lockEditingStatus(overFlowPayment.getBankSerial());
            // 保存工单信息EditChargeUpWorkerOrderBo
            chargeUpProxy.saveWorkOrder(editChargeUpRecordBo, editChargeUpRecordReqBO);
            if (editChargeUpRecordBo.isNeedBpmAudit()) {
                // 发起审批流程
                startCreateWorkOrder(editChargeUpRecordBo);
                updateTaskNo(overFlowPayment, editChargeUpRecordBo);
                startWorkOrderResp.setWorkOrderNo(editChargeUpRecordBo.getWorkOrderNo());
                startWorkOrderResp.setBpmNo(editChargeUpRecordBo.getTaskNo());
            } else {
                startEditChargeUpRecordInfo(editChargeUpRecordBo, editChargeUpRecordReqBO);
            }
        } finally {
            distributedLock.unlock(redisKey);
        }

        return startWorkOrderResp;
    }

    private void updateTaskNo(OverFlowPayment overFlowPayment, EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        OverFlowPayment updateOverFlowPayment = new OverFlowPayment();
        updateOverFlowPayment.setId(overFlowPayment.getId());
        OverFlowPaymentExtendBo extendBo = new OverFlowPaymentExtendBo();
        if (StringUtils.isNotEmpty(overFlowPayment.getExtend())) {
            extendBo = JSON.parseObject(overFlowPayment.getExtend(), OverFlowPaymentExtendBo.class);
        }
        extendBo.setWorkOrderNo(editChargeUpRecordBo.getWorkOrderNo());
        updateOverFlowPayment.setExtend(JSON.toJSONString(extendBo));
        overFlowPaymentMapper.updateByPrimaryKeySelective(updateOverFlowPayment);
    }

    private EditChargeUpRecordReqBO getEditChargeUpRecordReqBO(EditChargeUpRecordReq editChargeUpRecordReq) {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = new EditChargeUpRecordReqBO();
        BeanCopyUtil.copy(editChargeUpRecordReq, editChargeUpRecordReqBO);
        return editChargeUpRecordReqBO;
    }

    private void startEditChargeUpRecordInfo(EditChargeUpWorkerOrderBo editChargeUpRecordBo, EditChargeUpRecordReqBO editChargeUpRecordReqBO) {
        try {
            chargeUpTransactionService.startEditChargeUpRecordInfo(editChargeUpRecordReqBO);
            chargeUpProxy.updateChargeUpInfoUpdatePending(editChargeUpRecordBo.getWorkOrderNo(), editChargeUpRecordReqBO.getBankSerial(), ChargeUpUpdateStatusEnum.DONE.name(), null);
            chargeUpProxy.updateChargeUpUpdateWorkOrder(editChargeUpRecordBo.getWorkOrderNo(), WorkOrderStatusEnum.FINISHED.name(), null);
        } catch (Exception e) {
            log.error("修改挂账记录异常,workOrder[{}], bankSerial[{}]", editChargeUpRecordBo.getWorkOrderNo(), editChargeUpRecordReqBO.getBankSerial(), e);
            chargeUpProxy.updateChargeUpInfoUpdatePending(editChargeUpRecordBo.getWorkOrderNo(), editChargeUpRecordReqBO.getBankSerial(), ChargeUpUpdateStatusEnum.FAILED.name(), e.getMessage());
            chargeUpProxy.updateChargeUpUpdateWorkOrder(editChargeUpRecordBo.getWorkOrderNo(), WorkOrderStatusEnum.FAIL.name(), e.getMessage());
            Checker.throwClientException(e.getMessage());
        } finally {
            // 解锁
            overFlowPaymentService.unlockEditingStatus(editChargeUpRecordReqBO.getBankSerial());
        }


    }


    private EditChargeUpWorkerOrderBo convertEditChargeUpRecordReq(EditChargeUpRecordReqBO editChargeUpRecordReqBO, OverFlowPayment overFlowPayment) {
        String channel = Objects.nonNull(JSON.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(overFlowPayment.getChannel())) ?
                JSON.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(overFlowPayment.getChannel()).get("NAME").toString() : overFlowPayment.getChannel();
        EditChargeUpWorkerOrderBo editChargeUpWorkerOrderBo = new EditChargeUpWorkerOrderBo();
        String preMatchRemarkType = StringUtils.isBlank(overFlowPayment.getMatchRemark()) ? null : MatchRemarkTypeEnum.PHONE.getCode();
        editChargeUpWorkerOrderBo.setRequestSceneEnum(editChargeUpRecordReqBO.getRequestSceneEnum());
        editChargeUpWorkerOrderBo.setBankSerial(overFlowPayment.getBankSerial());
        editChargeUpWorkerOrderBo.setTransDate(DateUtil.conver2Str(overFlowPayment.getTransDate()));
        editChargeUpWorkerOrderBo.setTransTime(DateUtil.convert2Str(overFlowPayment.getTransDate(), HMS));
        editChargeUpWorkerOrderBo.setChargeUpDate(DateUtil.conver2Str(overFlowPayment.getChargeUpDate()));
        editChargeUpWorkerOrderBo.setPaymentName(overFlowPayment.getPaymentName());
        editChargeUpWorkerOrderBo.setPaymentAccount(overFlowPayment.getPaymentAccount());
        editChargeUpWorkerOrderBo.setTransAmount(overFlowPayment.getTransAmount());
        editChargeUpWorkerOrderBo.setOverflowAmount(overFlowPayment.getOverFlowAmount());
        editChargeUpWorkerOrderBo.setRepayChannel(channel);
        editChargeUpWorkerOrderBo.setNewMatchRemark(editChargeUpRecordReqBO.getMatchRemark());
        editChargeUpWorkerOrderBo.setNewMatchRemarkType(editChargeUpRecordReqBO.getMatchRemarkType());
        editChargeUpWorkerOrderBo.setMatchRemark(overFlowPayment.getMatchRemark());
        editChargeUpWorkerOrderBo.setMatchRemarkType(preMatchRemarkType);
        editChargeUpWorkerOrderBo.setAbstr(overFlowPayment.getAbstr());
        // 是否清空流水备注
        if (StringUtils.isNotBlank(editChargeUpRecordReqBO.getMatchRemarkType())) {
            boolean isDefault = MatchRemarkTypeEnum.DEFAULT.name().equals(editChargeUpRecordReqBO.getMatchRemarkType());
            if (!isDefault) {
                UserApplyInfoResp userApplyInfoResp = getUserApplyInfoResp(editChargeUpRecordReqBO.getMatchRemark(), editChargeUpRecordReqBO.getMatchRemarkType());
                editChargeUpWorkerOrderBo.setNewRepayUid(userApplyInfoResp.getUid());
                editChargeUpWorkerOrderBo.setNewRepayName(userApplyInfoResp.getName());
            }
        }
        // 获取当前用户
        if (StringUtils.isNotBlank(overFlowPayment.getRepayUid())) {
            editChargeUpWorkerOrderBo.setRepayUid(overFlowPayment.getRepayUid());
        }
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.CHARGE_UP_INFO_UPDATE);
        editChargeUpRecordReqBO.setWorkOrderNo(workOrderNo);
        editChargeUpWorkerOrderBo.setWorkOrderNo(workOrderNo);
        editChargeUpWorkerOrderBo.setAttachmentNos(editChargeUpRecordReqBO.getAttachmentNos());
        editChargeUpWorkerOrderBo.setOperator(editChargeUpRecordReqBO.getOperator());
        long updateCount = chargeUpProxy.findUpdateCount(overFlowPayment.getBankSerial(), ChargeUpUpdateStatusEnum.DONE.name());
        editChargeUpWorkerOrderBo.setUpdateCount(updateCount);
        editChargeUpWorkerOrderBo.setEnterAmount(overFlowPayment.getEnterAmount());
        boolean needBpmAudit = isNeedBpmAudit(editChargeUpRecordReqBO, overFlowPayment);
        editChargeUpWorkerOrderBo.setNeedBpmAudit(needBpmAudit);
        return editChargeUpWorkerOrderBo;
    }

    private void startCreateWorkOrder(EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        try {
            // 发起bpm
            ProcessInstanceResp processInstanceResp = flowplusRpcService.startChargeUpWorkOrderInfoUpdate(editChargeUpRecordBo);
            editChargeUpRecordBo.setTaskNo(processInstanceResp.getOrderNo());
            // 更新taskNo
            chargeUpProxy.updateChargeUpUpdateWorkOrderInfo(editChargeUpRecordBo.getWorkOrderNo(), editChargeUpRecordBo.getTaskNo());
        } catch (Exception e) {
            endChargeUpUpdateWorkOrder(editChargeUpRecordBo.getWorkOrderNo(), WorkOrderStatusEnum.EXCEPTION.name(), "bpm工单发起失败:" + e.getMessage());
            log.warn("bpm工单发起失败,workno[{}]", editChargeUpRecordBo.getWorkOrderNo(), e);
            Checker.throwClientException(e.getMessage());
        }

    }

    private void endChargeUpUpdateWorkOrder(String workOrderNo, String workOrderStatus, String message) {
        List<ChargeUpInfoUpdatePending> chargeUpInfoUpdatePendingList = chargeUpProxy.findAllByWorkOrderNo(workOrderNo);
        endChargeUpUpdateWorkOrder(workOrderNo, workOrderStatus, message, chargeUpInfoUpdatePendingList);
    }


    private boolean isNeedBpmAudit(EditChargeUpRecordReqBO editChargeUpRecordReqBO, OverFlowPayment overFlowPayment) {
        // 机器人不需要创建工单
        if (editChargeUpRecordReqBO.getRequestSceneEnum() == ChargeUpRequestSceneEnum.ONLINE_ROBOT) {
            return false;
        }
        // 判断预约人是否为付款人
        String matchRemarkType = editChargeUpRecordReqBO.getMatchRemarkType();
        // 是否清空流水备注-默认发起工单
        boolean isDefault = MatchRemarkTypeEnum.DEFAULT.name().equals(matchRemarkType);
        if (isDefault) {
            return true;
        }
        if (StringUtils.isBlank(editChargeUpRecordReqBO.getMatchRemark())) {
            return false;
        }
        return !isSelfChargeUpRecord(editChargeUpRecordReqBO.getMatchRemark(), overFlowPayment, matchRemarkType);
    }

    private boolean isSelfChargeUpRecord(String matchRemark, OverFlowPayment overFlowPayment, String matchRemarkType) {
        UserApplyInfoResp userInfo = getUserApplyInfoResp(matchRemark, matchRemarkType);
        return StringUtils.equals(userInfo.getName(), overFlowPayment.getPaymentName());
    }

    private boolean isSelfChargeUpRecord(String matchRemark, String uid, String matchRemarkType) {
        UserApplyInfoResp matchUserInfo = getUserApplyInfoResp(matchRemark, matchRemarkType);
        UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonas(uid);
        return StringUtils.equals(matchUserInfo.getName(), userInfo.getName());
    }

    /**
     * 获取用户信息
     *
     * @param matchRemark     请求体
     * @param matchRemarkType matchRemarkType
     * @return UserApplyInfoResp
     */
    public UserApplyInfoResp getUserApplyInfoResp(String matchRemark, String matchRemarkType) {
        CustomerInfoRes infoRes = overFlowPaymentService.getUidByStrAndType(matchRemark, matchRemarkType);
        log.info("【挂账记录修改】获取用户信息成功，用户信息：{}", infoRes);
        String repayUid = infoRes.getUid();
        // 获取当前用户-他人还款走工单
        return personasFeignClientProxy.findPersonas(repayUid);
    }

    /**
     * 校验
     *
     * @param editChargeUpRecordReqBO 请求体
     * @param overFlowPayment         溢缴款记录
     */
    public void handleByScene(EditChargeUpRecordReqBO editChargeUpRecordReqBO, OverFlowPayment overFlowPayment) {
        Checker.checkAndThrowException(StringUtils.isBlank(editChargeUpRecordReqBO.getBankSerial()), "bankSerial不能为空");
        if (editChargeUpRecordReqBO.getRequestSceneEnum() == ChargeUpRequestSceneEnum.ONLINE_ROBOT) {
            // 获取用户
            Checker.checkAndThrowException(StringUtils.isBlank(editChargeUpRecordReqBO.getUid()), "uid不能为空");
            // 获取当前用户
            UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonas(editChargeUpRecordReqBO.getUid());
            // 校验本人操作
            Checker.checkAndThrowException(!userInfo.getName().equals(overFlowPayment.getPaymentName()), "只支持本人修改银行流水信息");
            // 校验挂帐状态
            if (ChargeUpStatusEnum.getProcessingStatus().contains(overFlowPayment.getStatus())) {
                log.warn("该挂账流水正在被处理中:{}, status:{}", overFlowPayment.getBankSerial(), overFlowPayment.getStatus());
                throw new CjjClientException(12001, "该挂账流水正在被处理中，请稍后重试");
            }
            // 将操作人统一设置为ONLINE_ROBOT（兼容之前的方案）
            ParameterThreadLocal.setName(ChargeUpRequestSceneEnum.ONLINE_ROBOT.name());
            // 该流水来自对公账户
            Checker.checkAndThrowException(!overFlowPaymentService.isPublicAccount(overFlowPayment.getChannel()), "只支持修改对公账户流水");

        } else {
            // 校验挂帐状态
            if (ChargeUpStatusEnum.getProcessingStatus().contains(overFlowPayment.getStatus())) {
                log.warn("该挂账流水正在被处理中:{}, status:{}", overFlowPayment.getBankSerial(), overFlowPayment.getStatus());
                throw new CjjClientException(12001, "该挂账流水正在被处理中，请稍后重试");
            }
            // 溢缴款大于0
            if (StringUtils.isNotBlank(editChargeUpRecordReqBO.getMatchRemarkType()) || StringUtils.isNotBlank(editChargeUpRecordReqBO.getMatchRemark())) {
                Checker.checkAndThrowException(AmountUtil.null2Zero(overFlowPayment.getOverFlowAmount()) <= 0, "溢缴款为0，不支持修改流水备注");
                checkRepayOrderNo(editChargeUpRecordReqBO, overFlowPayment);
            }

        }
        String operator = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "admin" : ParameterThreadLocal.getName();
        editChargeUpRecordReqBO.setOperator(operator);
    }

    /**
     * 校验流水备注
     * 若修改备注时，提交的流水备注对应的UID 与现有的repayuid 一致，提交失败，提示"修改后入账UID与当前入账UID相同，无需修改"
     *
     * @param editChargeUpRecordReqBO 挂账修改BO
     * @param overFlowPayment         溢缴款记录
     */
    private void checkMatchRemark(EditChargeUpRecordReqBO editChargeUpRecordReqBO, OverFlowPayment overFlowPayment) {
        final String matchRemark = editChargeUpRecordReqBO.getMatchRemark();
        final String matchRemarkType = editChargeUpRecordReqBO.getMatchRemarkType();
        final String repayUid = overFlowPayment.getRepayUid();

        // 未勾选修改流水备注或初始化不需要校验
        if (StringUtils.isBlank(matchRemarkType) || DEFAULT.equals(matchRemarkType)) {
            return;
        }
        // 根据备注类型获取用户信息
        UserApplyInfoResp userInfo = getUserApplyInfoResp(matchRemark, matchRemarkType);
        if (userInfo == null || StringUtils.isBlank(userInfo.getUid())) {
            log.error("【挂账记录修改】获取用户UID失败，matchRemark: {}, matchRemarkType: {}", matchRemark, matchRemarkType);
            throw new CjjClientException(12001, "根据流水备注获取用户信息失败");
        }

        // 校验UID是否相同
        final String newUid = userInfo.getUid();
        if (newUid.equals(repayUid)) {
            throw new CjjClientException(12001, "修改后入账UID与当前入账UID相同，无需修改");
        }
    }

    private void checkRepayOrderNo(EditChargeUpRecordReqBO editChargeUpRecordReqBO, OverFlowPayment overFlowPayment) {
        String repayOrderNo = overFlowPayment.getRepayOrderNo();
        if (StringUtils.isBlank(repayOrderNo)) {
            return;
        }
        LoanInfoNewItemFeign loanInfoNewItemFeign = null;
        try {
            // 订单号无效直接跳过
            loanInfoNewItemFeign = tnqBillClientProxy.findByBill(repayOrderNo, RangeType.L);
        } catch (Exception e) {
            log.warn("未找到订单[{}]", repayOrderNo, e);
            return;
        }
        String orderUid = loanInfoNewItemFeign.getUid();
        String matchRemarkType = editChargeUpRecordReqBO.getMatchRemarkType();
        boolean isDefault = MatchRemarkTypeEnum.DEFAULT.name().equals(matchRemarkType);
        Checker.checkAndThrowException(isDefault, "该流水摘要存在订单号，不支持初始化该笔流水备注");
        // 判断备注解析的repayUid是否和orderUid一致
        boolean selfChargeUpRecord = isSelfChargeUpRecord(editChargeUpRecordReqBO.getMatchRemark(), orderUid, matchRemarkType);
        Checker.checkAndThrowException(!selfChargeUpRecord, "备注对应客户与摘要订单号归属不一致");
    }

    /*
     * 查询挂账记录修改日志
     * */
    public EditChargeUpLogsResp queryEditChargeUpLogs(String bankSerial) {
        EditChargeUpLogsResp editChargeUpLogsResp = new EditChargeUpLogsResp();
        List<ChargeUpUpdateLog> chargeUpUpdateLogs = chargeUpUpdateLogService.queryChargeUpUpdateLogByBankSerial(bankSerial);
        // 把初始化的修改记录过滤掉
        List<ChargeUpUpdateLog> chargeUpUpdateLogList = chargeUpUpdateLogs.stream().filter(chargeUpUpdateLog -> StringUtils.isNotBlank(chargeUpUpdateLog.getUpdateParameter())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(chargeUpUpdateLogList)) {
            buildEditChargeUpLogsResp(chargeUpUpdateLogList, editChargeUpLogsResp);
        }
        return editChargeUpLogsResp;
    }

    private void buildEditChargeUpLogsResp(List<ChargeUpUpdateLog> chargeUpUpdateLogs, EditChargeUpLogsResp editChargeUpLogsResp) {
        List<EditChargeUpInfoBo> editChargeUpInfoBos = Lists.newArrayList();
        for (ChargeUpUpdateLog chargeUpUpdateLog : chargeUpUpdateLogs) {
            EditChargeUpInfoBo editChargeUpInfoBo = new EditChargeUpInfoBo();
            LocalDateTime localDateTime = DateTransUtil.dateToLocalDateTime(chargeUpUpdateLog.getCreatedAt());
            String time = DateTransUtil.localDateTimeToString(localDateTime, ChargeUpConstants.FORMAT2_DATE_TIME);
            editChargeUpInfoBo.setUpdateTime(time);
            editChargeUpInfoBo.setOperator(chargeUpUpdateLog.getOperator());
            // 部门信息暂时为空
            editChargeUpInfoBo.setDeptInfo(StringUtils.EMPTY);
            editChargeUpInfoBo.setUpdateParameter(buildParameterDesc(chargeUpUpdateLog.getUpdateParameter()));
            editChargeUpInfoBo.setBeforeUpdateValue(chargeUpUpdateLog.getBeforeUpdateValue());
            editChargeUpInfoBo.setAfterUpdateValue(chargeUpUpdateLog.getAfterUpdateValue());
            if (checkMaskRole() && PhoneNumUtil.isPhone(chargeUpUpdateLog.getBeforeUpdateValue())) {
                editChargeUpInfoBo.setBeforeUpdateValue(workOrderCommonService.desensitization(chargeUpUpdateLog.getBeforeUpdateValue(), TuominEnum.MOBILE));
            }
            if (checkMaskRole() && PhoneNumUtil.isPhone(chargeUpUpdateLog.getAfterUpdateValue())) {
                editChargeUpInfoBo.setAfterUpdateValue(workOrderCommonService.desensitization(chargeUpUpdateLog.getAfterUpdateValue(), TuominEnum.MOBILE));
            }
            ChargeUpUpdateLogExtent chargeUpUpdateLogExtent = Optional.ofNullable(chargeUpUpdateLog.getRsv1()).map(e -> JSON.parseObject(e, ChargeUpUpdateLogExtent.class)).orElse(new ChargeUpUpdateLogExtent());
            enhanceEditChargeUpInfoBo(editChargeUpInfoBo, chargeUpUpdateLogExtent, chargeUpUpdateLog);
            editChargeUpInfoBos.add(editChargeUpInfoBo);
        }
        editChargeUpLogsResp.setEditChargeUpInfoList(editChargeUpInfoBos);

    }

    private void enhanceEditChargeUpInfoBo(ChargeDetailsResp chargeDetailsResp, OverFlowPaymentExtendBo overFlowPaymentExtendBo) {
        Optional.ofNullable(overFlowPaymentExtendBo.getWorkOrderNo()).map(e -> chargeUpProxy.queryWorkOrderByWorkOrderNo(e)).ifPresent(chargeUpInfoUpdateWorkOrder -> chargeDetailsResp.setTaskNo(chargeUpInfoUpdateWorkOrder.getTaskNo()));
    }

    private void enhanceEditChargeUpInfoBo(EditChargeUpInfoBo editChargeUpInfoBo, ChargeUpUpdateLogExtent chargeUpUpdateLogExtent, ChargeUpUpdateLog chargeUpUpdateLog) {
        ChargeUpInfoUpdatePending chargeUpInfoUpdatePending = Optional.ofNullable(chargeUpUpdateLogExtent.getWorkOrderNo()).map(e -> chargeUpProxy.findByWorkOrderNoAndBankSerial(e, chargeUpUpdateLog.getBankSerial(), null)).orElse(null);
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = Optional.ofNullable(chargeUpUpdateLogExtent.getWorkOrderNo()).map(e -> chargeUpProxy.queryWorkOrderByWorkOrderNo(e)).orElse(null);
        if (chargeUpInfoUpdatePending != null && chargeUpInfoUpdateWorkOrder != null) {
            editChargeUpInfoBo.setWorkOrderNo(chargeUpInfoUpdateWorkOrder.getWorkOrderNo());
            editChargeUpInfoBo.setTaskNo(chargeUpInfoUpdateWorkOrder.getTaskNo());
            editChargeUpInfoBo.setBeforeRepayUid(chargeUpInfoUpdatePending.getRepayUid());
            editChargeUpInfoBo.setAfterRepayUid(chargeUpInfoUpdatePending.getNewRepayUid());
        }
    }

    private String buildParameterDesc(String updateParameter) {
        String desc = configs.getEditMapDesc().get(updateParameter);
        if (StringUtils.isNotEmpty(desc)) {
            return desc;
        } else {
            return updateParameter;
        }
    }

    /*
     * 挂账记录修改前锁状态CHARGE_UP_EDITING
     * */
    public void lockEditingStatus(String bankSerial) {
        if (configs.getChargeUpConfigBo().isOpen()) {
            log.info("走新的方法");
            return;
        }
        chargeUpProxy.lockEditingStatus(bankSerial);
    }

    public void exportFile(GetChargeDetailsResp getChargeDetailsResp) {

        List<ChargeDetailsResp> chargeDetailsResps = getChargeDetailsResp.getChargeDetailsResps();

    }

    @Transactional(transactionManager = "transactionManager0")
    public void defaultUnlock(String bankSerial) {
        if (configs.getChargeUpConfigBo().isOpen()) {
            log.info("走新的方法");
            return;
        }
        if (StringUtils.isNotBlank(bankSerial)) {
            chargeUpUpdateLogService.removeInitStatusByBankSerialAndOperator(EditStatusEnum.INIT.name(), bankSerial, ParameterThreadLocal.getUid(), EditStatusEnum.DONE.name());
            overFlowPaymentService.unlockEditingStatus(bankSerial);
            return;
        }
        if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
            return;
        }
        List<ChargeUpUpdateLog> chargeUpUpdateLogs = chargeUpUpdateLogService.queryStatusByOperator(EditStatusEnum.INIT.name(), ParameterThreadLocal.getUid());
        if (CollectionUtils.isEmpty(chargeUpUpdateLogs)) {
            return;
        }
        List<String> bankSerials = chargeUpUpdateLogs.stream().map(ChargeUpUpdateLog::getBankSerial).collect(Collectors.toList());
        bankSerials.forEach(item -> chargeUpUpdateLogService.removeInitStatusByBankSerialAndOperator(EditStatusEnum.INIT.name(), item, ParameterThreadLocal.getUid(), EditStatusEnum.DEFAULT_UNLOCK.name()));
        bankSerials.forEach(item -> overFlowPaymentService.unlockEditingStatus(item));
    }

    public void bpmWorkOrderApprove(ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andTaskNoEqualTo(bpmWorkOrderApproveReq.getWorkOrderNo())
                .andStatusEqualTo(WorkOrderStatusEnum.APPROVING.name());
        ChargeUpWorkOrder chargeUpWorkOrder = new ChargeUpWorkOrder();
        chargeUpWorkOrder.setApproveBizSerial(bpmWorkOrderApproveReq.getBizSerial());
        chargeUpWorkOrder.setStatus(WorkOrderStatusEnum.APPROVED.name());
        chargeUpWorkOrder.setReviewResult(bpmWorkOrderApproveReq.getReviewResult());
        chargeUpWorkOrder.setAuditDate(new Date());
        chargeUpWorkOrder.setAuditor(bpmWorkOrderApproveReq.getAuditor());
        chargeUpWorkOrder.setDifferentCount(bpmWorkOrderApproveReq.getDifferentCount());
        chargeUpWorkOrder.setSameCount(bpmWorkOrderApproveReq.getSameCount());
        if ("不同意".equals(bpmWorkOrderApproveReq.getActionName())) {
            chargeUpWorkOrder.setRejectReason(bpmWorkOrderApproveReq.getCommentMsg());
        }

        int i = chargeUpWorkOrderMapper.updateByExampleSelective(chargeUpWorkOrder, workOrderExample);
        if (i == 0) {
            Checker.throwClientException("您来晚了,该工单已经被审批过了！");
        }

        log.info("执行挂帐bpm工单审批：{}", bpmWorkOrderApproveReq.getWorkOrderNo());
        Map<String, Object> chargeUpWorkOrderConfig = configs.getChargeUpWorkOrderConfig();
        String uid = ParameterThreadLocal.getUid();
        Map<String, String> param = new HashMap<>();
        param.put("submitUid", uid); // 审批人（摩卡系统uuid和下面的p_u相同）
        param.put("processKey", chargeUpWorkOrderConfig.get("processKey").toString()); // processKey
        param.put("taskInstId", bpmWorkOrderApproveReq.getTaskInstId()); // 任务实例ID
        param.put("processInstId", bpmWorkOrderApproveReq.getProcessInstId()); // e流程实例ID
        param.put("actionName", bpmWorkOrderApproveReq.getActionName()); // 审核动作（默认为同意/不同意）
        param.put("commentMsg", bpmWorkOrderApproveReq.getCommentMsg()); // 审批意见/留言
        oaPlusFeignDelegator.completeTask(param);
    }

    public void chargeOffBpmWorkOrderApprove(ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        ChargeOffWorkOrderExample workOrderExample = new ChargeOffWorkOrderExample();
        workOrderExample.createCriteria().andWorkNoEqualTo(bpmWorkOrderApproveReq.getWorkOrderNo())
                .andStatusEqualTo(WorkOrderStatusEnum.APPROVING.name());
        ChargeOffWorkOrder chargeOffWorkOrder = new ChargeOffWorkOrder();
        chargeOffWorkOrder.setStatus(WorkOrderStatusEnum.APPROVED.name());
        chargeOffWorkOrder.setAuditor(ParameterThreadLocal.getName());
        chargeOffWorkOrder.setUpdatedAt(new Date());
        chargeOffWorkOrder.setUpdatedBy(ParameterThreadLocal.getName());

        if ("不同意".equals(bpmWorkOrderApproveReq.getActionName())) {
            chargeOffWorkOrder.setRejectReason(bpmWorkOrderApproveReq.getCommentMsg());
        }

        int i = chargeOffWorkOrderMapper.updateByExampleSelective(chargeOffWorkOrder, workOrderExample);
        if (i == 0) {
            Checker.throwClientException("您来晚了,该工单已经被审批过了！");
        }

        log.info("执行销账bpm工单审批：{}", bpmWorkOrderApproveReq.getWorkOrderNo());
        Map<String, Object> chargeUpWorkOrderConfig = configs.getChargeOffWorkOrderConfig();
        String uid = ParameterThreadLocal.getUid();
        Map<String, String> param = new HashMap<>();
        param.put("submitUid", uid); // 审批人（摩卡系统uuid和下面的p_u相同）
        param.put("processKey", chargeUpWorkOrderConfig.get("processKey").toString()); // processKey
        param.put("taskInstId", bpmWorkOrderApproveReq.getTaskInstId()); // 任务实例ID
        param.put("processInstId", bpmWorkOrderApproveReq.getProcessInstId()); // e流程实例ID
        param.put("actionName", bpmWorkOrderApproveReq.getActionName()); // 审核动作（默认为同意/不同意）
        param.put("commentMsg", bpmWorkOrderApproveReq.getCommentMsg()); // 审批意见/留言
        oaPlusFeignDelegator.completeTask(param);
    }

    public ChargeUpWorkOrderDetailResp queryWorkOrderDetail(String taskNo) {
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andTaskNoEqualTo(taskNo);
        List<ChargeUpWorkOrder> chargeUpWorkOrders = chargeUpWorkOrderMapper.selectByExampleWithBLOBs(workOrderExample);
        if (CollectionUtils.isEmpty(chargeUpWorkOrders)) {
            log.warn("没有找到该挂账工单！{}", taskNo);
            Checker.throwClientException("没有找到该挂账工单！" + taskNo);
        }
        ChargeUpWorkOrder chargeUpWorkOrder = chargeUpWorkOrders.get(0);
        List<ChargeUpTransLog> transLogs = chargeUpTransLogService.getChargeUpTransLogByBizSerial(chargeUpWorkOrder.getBizSerial());
        if (CollectionUtils.isEmpty(transLogs)) {
            log.warn("没有找到该挂账工单的挂帐详情！{}", taskNo);
            Checker.throwClientException("没有找到该挂账工单的挂帐详情！" + taskNo);
        }
        List<ChargeUpTransLog> sortTransLogs = transLogs.stream().sorted(Comparator.comparing(ChargeUpTransLog::getTransDate)).collect(Collectors.toList());
        ChargeUpTransLog firstTransLog = sortTransLogs.get(0);
        ChargeUpTransLog lastTransLog = sortTransLogs.get(sortTransLogs.size() - 1);

        ChargeUpWorkOrderDetailResp.ChargeUpWorkOrderDetailRespBuilder builder = ChargeUpWorkOrderDetailResp.builder();
        builder.sameCount(chargeUpWorkOrder.getSameCount());
        builder.differentCount(chargeUpWorkOrder.getDifferentCount());
        builder.rejectReason(chargeUpWorkOrder.getRejectReason());
        builder.totalCount(chargeUpWorkOrder.getChargeUpCount());
        builder.totalAmount(chargeUpWorkOrder.getChargeUpTotalAmount());
        builder.repayChannel(chargeUpWorkOrder.getChargeUpChannel());
        builder.transStartDate(firstTransLog.getTransDate());
        builder.transEndDate(lastTransLog.getTransDate());
        builder.remark("最后一笔流水号:" + lastTransLog.getBankSerial());

        JSONObject jsonObject = JSON.parseObject(chargeUpWorkOrder.getExtend());
        if (Objects.nonNull(jsonObject.get("attachmentNos"))) {
            builder.fileList(workOrderService.getFileBo((List<String>) jsonObject.get("attachmentNos")));
        }
        return builder.build();
    }

    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg flowplusWorkOrderMsg, ChargeSubTypeEnum chargeSubTypeEnum) {
        String workOrderNo = flowplusWorkOrderMsg.getWorkOrderNo();
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<ChargeUpWorkOrder> chargeUpWorkOrders = chargeUpWorkOrderMapper.selectByExampleWithBLOBs(workOrderExample);
        if (CollectionUtils.isEmpty(chargeUpWorkOrders)) {
            log.warn("挂账工单不存在,请核对!{}", workOrderNo);
            Checker.throwClientException("挂账工单不存在！请核对！" + workOrderNo);
        }
        try {
            distributedLock.lock(Constants.CHARGE_UP_LOCK_PRE + workOrderNo);
            chargeUpWorkOrders = chargeUpWorkOrderMapper.selectByExampleWithBLOBs(workOrderExample);
            ChargeUpWorkOrder chargeUpWorkOrder = chargeUpWorkOrders.get(0);
            List<String> statusList = Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name());
            if (statusList.contains(chargeUpWorkOrder.getStatus())) {
                log.info("该挂帐工单已被处理！{}", workOrderNo);
                return;
            }
            try {
                String status = flowplusWorkOrderMsg.getStatus();
                WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(status);
                switch (workOrderStatusEnum) {
                    case SUCCESS:
                        log.info("工单已成功结案，工单号:{}", workOrderNo);
                        chargeUpTransactionService.updateChargeUpWorkOrder(workOrderNo, workOrderStatusEnum.name(), null);
                        chargeUpTransactionService.startChargeUp(chargeUpWorkOrder, chargeSubTypeEnum);
                        break;
                    case EXPIRED:
                        log.info("挂账工单审批已过期,工单号:{}", workOrderNo);
                        chargeUpTransactionService.updateChargeUpWorkOrder(workOrderNo, workOrderStatusEnum.name(), "工单审批过期");
                        break;
                    case REJECTED:
                        log.info("挂账工单被踢腿,工单号:{}", workOrderNo);
                        chargeUpTransactionService.updateChargeUpWorkOrder(workOrderNo, workOrderStatusEnum.name(), flowplusWorkOrderMsg.getRejectReason());
                        break;
                    default:
                        log.error("挂帐工单[{}]状态{}非法", workOrderNo, workOrderStatusEnum.name());
                        break;
                }
            } catch (Exception e) {
                log.error("挂账工单审批回调执行异常:{}", workOrderNo);
                chargeUpTransactionService.updateChargeUpWorkOrder(chargeUpWorkOrder.getWorkOrderNo(), WorkOrderStatusEnum.EXCEPTION.name(), null);
                ChargeUpTransLog updateTransLog = new ChargeUpTransLog();
                updateTransLog.setStatus(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
                chargeUpTransLogService.updateChargeUpTransLogByBizSerial(chargeUpWorkOrder.getBizSerial(), updateTransLog);
            }
        } finally {
            distributedLock.unlock(Constants.OFFLINE_REPAY_LOCK_PRE + workOrderNo);
        }
    }

    /**
     * 获取银流水
     *
     * @param channel 渠道
     * @param date    日期，格式：yyyyMMdd HHmmss
     */
    public void getBankFlowToChargeUp(String channel, String date, ChargeSubTypeEnum chargeSubTypeEnum) {
        ChargeUpConfigBo chargeUpConfigBo = configs.getChargeUpConfigBo();
        Date startTime = null;
        Date endTime = null;
        if (StringUtils.isNotBlank(date)) {
            String[] split = date.split("-");
            startTime = DateUtil.convert2Date(split[0], DateUtil.ALL);
            endTime = DateUtil.convert2Date(split[1], DateUtil.ALL);
        } else {
            List<BankTransFlowInfo> transFlowInfos = bankTransFlowInfoMapper.selectLastTransFlowInfo(channel);
            if (CollectionUtils.isNotEmpty(transFlowInfos)) {
                for (BankTransFlowInfo transFlowInfo : transFlowInfos) {
                    startTime = DateUtil.convert2Date(transFlowInfo.getTransDate() + " " + transFlowInfo.getTransTime(), DateUtil.ALL);
                    // 时间往前面放一点
                    startTime = new Date(startTime.getTime() - 120000);
                    endTime = new Date();
                    int dayDiff = DateUtil.getDiffDays(startTime, endTime);
                    if (chargeUpConfigBo.getQueryBankMaxIntervalDays() != null && dayDiff > chargeUpConfigBo.getQueryBankMaxIntervalDays()) {
                        log.info("对公账户({})查询间隔({})大于阈值({}),兜底以{}~{}进行查询", channel, dayDiff, chargeUpConfigBo.getQueryBankMaxIntervalDays(), startTime, endTime);
                        startTime = DateUtil.addDays(endTime, -chargeUpConfigBo.getQueryBankMaxIntervalDays());
                    }
                    if (endTime.after(startTime)) {
                        break;
                    }
                }
            }
            if (CollectionUtils.isEmpty(transFlowInfos) || (!endTime.after(startTime))) {
                Calendar now = Calendar.getInstance();
                endTime = now.getTime();
                now.add(Calendar.HOUR, -8);
                startTime = now.getTime();
            }
        }
        // 获取银行流水
        List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> transList = getGetCmbcTransInfo(startTime, endTime, channel);
        // 保存银行流水
        saveBankFlowInfo(transList, channel);
        // 挂帐
        List<String> uidList = chargeUpTransactionService.doChargeUp(chargeSubTypeEnum);
        postLoanService.deletePostLoanQueryCache(uidList);
    }

    private void saveBankFlowInfo(List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> ntstllstzList, String channel) {
        if (CollectionUtils.isNotEmpty(ntstllstzList)) {
            BankTransFlowInfoExample bankTransFlowInfoExample = new BankTransFlowInfoExample();
            List<BankTransFlowInfo> flowInfos = new ArrayList<>();
            List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> filterInfos = ntstllstzList.stream().filter(r ->
                    (!EXCLUDE_LIST.contains(r.getTrsCod())) && StringUtils.isBlank(r.getTrsAmtd())).collect(Collectors.toList());
            List<String> bankSerials = filterInfos.stream().map(GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz::getRefNbr)
                    .filter(StringUtils::isNotBlank).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(bankSerials)) {
                bankTransFlowInfoExample.clear();
                bankTransFlowInfoExample.createCriteria().andBankSerialIn(bankSerials);
                List<BankTransFlowInfo> transFlowInfos = bankTransFlowInfoMapper.selectByExample(bankTransFlowInfoExample);
                if (CollectionUtils.isNotEmpty(transFlowInfos)) {
                    List<String> existedList = transFlowInfos.stream().map(BankTransFlowInfo::getBankSerial).collect(Collectors.toList());
                    filterInfos.removeIf(f -> existedList.contains(f.getRefNbr()));
                }
            }
            log.info("本次获取到新的挂账流水{}条!", filterInfos.size());
            if (CollectionUtils.isNotEmpty(filterInfos)) {
                convertBankTransFlowInfo(flowInfos, filterInfos, channel);
                bankTransFlowInfoMapper.batchInsertSelective(flowInfos);
            }
        }
    }

    private void convertBankTransFlowInfo(List<BankTransFlowInfo> flowInfos,
                                          List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> respInfos,
                                          String channel) {
        String channelStr = StringUtils.isNotBlank(channel) ? channel : DEFAULT_CHANNEL;
        for (GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz respInfo : respInfos) {
            String transDate = respInfo.getEtyDat();
            String transTime = respInfo.getEtyTim();
            String transAmount = respInfo.getTrsAmtc();
            String bankSerial = respInfo.getRefNbr();
            BankTransFlowInfo bankTransFlowInfo = new BankTransFlowInfo();
            bankTransFlowInfo.setStatus(BankFlowProcessStatusEnum.INIT.name());
            bankTransFlowInfo.setBankSerial(StringUtils.isNotBlank(bankSerial) ? bankSerial : null);
            bankTransFlowInfo.setTransAmount(transAmount);
            bankTransFlowInfo.setTransDate(transDate);
            bankTransFlowInfo.setTransTime(transTime);
            bankTransFlowInfo.setPaymentName(respInfo.getRpyNam());
            bankTransFlowInfo.setPaymentAccount(respInfo.getRpyAcc());
            bankTransFlowInfo.setBankName(respInfo.getRpyBnk());
            bankTransFlowInfo.setRemark(respInfo.getNaryur());
            bankTransFlowInfo.setCreatedAt(new Date());
            bankTransFlowInfo.setChannel(channelStr);
            if (StringUtils.isAnyBlank(bankSerial, transAmount, transDate, transAmount)) {
                bankTransFlowInfo.setStatus(BankFlowProcessStatusEnum.EXCEPTION.name());
            } else {
                Map<String, Object> getCMBFlowConfig = configs.getGetCMBFlowConfig();
                Integer maxAmount = (Integer) getCMBFlowConfig.get("maxAmount");
                maxAmount = maxAmount == null ? MAX_AMOUNT : maxAmount;
                maxAmount = BigDecimal.valueOf(maxAmount).multiply(new BigDecimal(100)).intValue();
                try {
                    // 校验时间格式和金额
                    LocalDate.parse(transDate, DateTimeFormatter.ofPattern(DateUtil.NYR));
                    LocalTime.parse(transTime, DateTimeFormatter.ofPattern(DateUtil.HMS));
                    int l = new BigDecimal(transAmount).multiply(new BigDecimal(100)).intValue();
                    if (l > maxAmount) {
                        bankTransFlowInfo.setStatus(BankFlowProcessStatusEnum.REMOVED.name());
                        LogMonitorUtils.logMonitor(AoLogMonitorEnum.CHARGE_UP_ACCOUNT);
                    }
                } catch (Exception e) {
                    log.info("银行流水中发现异常数据bankSerial:{},transDate:{},transTime:{},transAmount:{}",
                            bankSerial, transDate, transTime, transAmount);
                    bankTransFlowInfo.setStatus(BankFlowProcessStatusEnum.EXCEPTION.name());
                }
            }
            flowInfos.add(bankTransFlowInfo);
        }
    }

    private List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> getGetCmbcTransInfo(Date startTime, Date endTime, String channel) {
        Map<String, Object> cmbFlowConfig = configs.getGetCMBFlowConfig();
        String publicAccountNo = "";
        String bankNo = "";
        // 兼容以前的
        if (StringUtils.isBlank(channel)) {
            log.info("getGetCmbcTransInfo 走以前的");
            publicAccountNo = (String) cmbFlowConfig.get("bankAccount");
            bankNo = (String) cmbFlowConfig.get("bankNo");
        } else {
            // 后续新增渠道的都走这里
            log.info("getGetCmbcTransInfo 走新的的");
            publicAccountNo = (String) cmbFlowConfig.get(channel);
            // 后续新增的分行号都用这种前缀配置
            bankNo = (String) cmbFlowConfig.get(BANK_NO + channel);
        }
        GetCmbcTransInfoReq getCmbcTransInfoReq = GetCmbcTransInfoReq.builder().accnbr(publicAccountNo)
                .bbknbr(bankNo).bgndAt(startTime).enddAt(endTime).build();
        GetCmbcTransInfoResp payTransInfo = accountFeignClient.getCmbcPayTransInfo(getCmbcTransInfoReq);
        Checker.checkAndThrowException(payTransInfo == null, "获取银行交易流水接口异常");
        return payTransInfo.getNtstllstzList();
    }

    public void supplementOverFlowPaymentUserInfo(String externalData) {
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectUserInfoIsEmpty(0);
        int total = 0;
        while (CollectionUtils.isNotEmpty(overFlowPayments)) {
            for (OverFlowPayment overFlowPayment : overFlowPayments) {
                String accountUid = null;
                String repayUid = null;
                if (StringUtils.isBlank(overFlowPayment.getUid())) {
                    accountUid = chargeUpTransactionService.getPayerUidByAccount(overFlowPayment.getPaymentAccount());
                }
                if (StringUtils.isBlank(overFlowPayment.getRepayUid())) {
                    repayUid = overFlowPaymentService.getUidByRemark(overFlowPayment);
                }
                if (!StringUtils.isAllBlank(accountUid, repayUid)) {
                    OverFlowPayment flowPayment = new OverFlowPayment();
                    flowPayment.setId(overFlowPayment.getId());
                    if (StringUtils.isNotBlank(repayUid)) {
                        flowPayment.setRepayUid(repayUid);
                    }
                    if (StringUtils.isNotBlank(accountUid)) {
                        flowPayment.setUid(accountUid);
                    }
                    int i = overFlowPaymentMapper.updateByPrimaryKeySelective(flowPayment);
                    total += i;
                }
            }
            OverFlowPayment overFlowPayment = overFlowPayments.get(overFlowPayments.size() - 1);
            overFlowPayments = overFlowPaymentMapper.selectUserInfoIsEmpty(overFlowPayment.getId());
        }
        log.info("本次共刷挂账记录的用户信息{}条", total);
    }

    public void autoChargeUpOnline(List<AutoChargeUpOnlineReq> autoChargeUpList, ChargeSubTypeEnum chargeSubTypeEnum) {
        List<String> bankSerials = autoChargeUpList.stream().map(AutoChargeUpOnlineReq::getBankSerial).collect(Collectors.toList());
        List<OverFlowPayment> existList = overFlowPaymentService.getOverFlowPayment(bankSerials);
        List<String> existBankSerial = existList.stream().map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
        autoChargeUpList = autoChargeUpList.stream().filter(b -> !existBankSerial.contains(b.getBankSerial())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(autoChargeUpList)) return;
        List<String> cardIds = autoChargeUpList.stream().map(AutoChargeUpOnlineReq::getCardId)
                .filter(StringUtils::isNotBlank).collect(Collectors.toList());
        Map<String, CardVo> cardVoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(cardIds)) {
            CardIdsForm cardIdsForm = new CardIdsForm();
            cardIdsForm.setCardIds(cardIds);
            CardsWrapper cardsByCardIds = cardProxy.getCardsByCardIds(cardIdsForm);
            Map<String, CardVo> cardVo = cardsByCardIds.getCards().stream().collect(Collectors.toMap(CardVo::getCardId, Function.identity()));
            cardVoMap.putAll(cardVo);
        }
        List<OverFlowPayment> overFlowPayments = autoChargeUpList.stream().map(c -> {
            Checker.checkAndThrowException(StringUtils.isBlank(c.getBankSerial()), "银行流水号不能为空！");
            Checker.checkAndThrowException(c.getTransAmount() <= 0, "挂帐金额必须大0！");
            Checker.checkAndThrowException(StringUtils.isBlank(c.getChannel()), "挂账渠道不能为空！");
            OverFlowPayment overFlowPayment = new OverFlowPayment();
            // 根据cardId获取账户号
            if (StringUtils.isNotBlank(c.getCardId())) {
                CardVo cardVo = cardVoMap.get(c.getCardId());
                if (cardVo != null) {
                    overFlowPayment.setPaymentAccount(cardVo.getCardNo());
                    overFlowPayment.setAccountBank(cardVo.getBankName());
                    overFlowPayment.setPaymentName(cardVo.getUname());
                    overFlowPayment.setUid(chargeUpTransactionService.getPayerUidByAccount(cardVo.getCardNo()));
                }
            }
            overFlowPayment.setBankSerial(c.getBankSerial());
            overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
            overFlowPayment.setChargeUpId(c.getOperator());
            overFlowPayment.setTransAmount(c.getTransAmount());
            overFlowPayment.setOverFlowAmount(c.getTransAmount());
            overFlowPayment.setTransDate(c.getTransDateTime());
            overFlowPayment.setAbstr(c.getRemark());
            overFlowPayment.setChannel(converterChannel(c.getMerchId(), c.getUid()));
            overFlowPayment.setChargeUpDate(new Date());
            overFlowPayment.setRepayUid(c.getUid());
            return overFlowPayment;
        }).collect(Collectors.toList());
        overFlowPaymentService.saveOverFlowPayment(overFlowPayments, chargeSubTypeEnum);
    }

    public void autoChargeUpSubmit(List<SdRefundChargeUpSubmitReq> autoChargeUpList, ChargeSubTypeEnum chargeSubTypeEnum) {
        List<String> bizSerials = autoChargeUpList.stream().map(SdRefundChargeUpSubmitReq::getBizSerial).collect(Collectors.toList());
        List<OverFlowPayment> existList = overFlowPaymentService.getOverFlowPayment(bizSerials);
        List<String> existBankSerial = existList.stream().map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
        autoChargeUpList = autoChargeUpList.stream().filter(b -> !existBankSerial.contains(b.getBizSerial())).collect(Collectors.toList());
        Checker.checkArgument(CollectionUtils.isNotEmpty(autoChargeUpList), "重复挂帐");

        Map<String, SdRefundChargeUpSubmitReq> map = autoChargeUpList.stream()
                .collect(Collectors.toMap(SdRefundChargeUpSubmitReq::getBizSerial, Function.identity()));
        List<OverFlowPayment> overFlowPayments = bizSerials.stream().map(bizSerial -> {
            SdRefundChargeUpSubmitReq sdRefundChargeUpSubmitReq = map.get(bizSerial);
            OverFlowPayment overFlowPayment = new OverFlowPayment();

            QueryTransLogReq queryTransLogReq = QueryTransLogReq.builder().bizSerial(bizSerial)
                    .transType(TransType.USER_PAY.name()).result(Constants.SUCCESS)
                    .createdAtBegin(DateUtil.currentDateAddDay(sdRefundChargeUpSubmitReq.getTransDateTime(), -1))
                    .createdAtEnd(DateUtil.currentDateAddDay(sdRefundChargeUpSubmitReq.getTransDateTime(), 1)).build();
            TransLogListResp transLogListResp = paymentMgrFeignClient.getTransLogList(queryTransLogReq);
            Checker.checkArgument(!Objects.isNull(transLogListResp)
                    && CollectionUtils.isNotEmpty(transLogListResp.getTransLogList()), "未查询到相关交易记录");

            TransLogShortInfoBo transLogShortInfoBo = transLogListResp.getTransLogList().get(0);
            Checker.checkArgument(StringUtils.isNotBlank(transLogShortInfoBo.getUid()), "未查询到uid");
            CardsWrapper cards = cardProxy.getCards(transLogShortInfoBo.getUid(), null, null, null, null);
            List<CardVo> cardVos = cards.getCards();
            Checker.checkArgument(CollectionUtils.isNotEmpty(cardVos), "未查询到相关卡记录");

            cardVos = cardVos.stream().filter(card -> transLogShortInfoBo.getCardNo()
                    .substring(transLogShortInfoBo.getCardNo().length() - 4)
                    .equals(card.getCardNo().substring(card.getCardNo().length() - 4))).collect(Collectors.toList());

            Checker.checkArgument(CollectionUtils.isNotEmpty(cardVos), "未查询到卡匹配记录");
            CardVo cardVo = cardVos.get(0);
            Date date = new Date();
            overFlowPayment.setPaymentAccount(cardVo.getCardNo());
            overFlowPayment.setAccountBank(cardVo.getBankName());
            overFlowPayment.setPaymentName(cardVo.getUname());
            overFlowPayment.setUid(transLogShortInfoBo.getUid());
            overFlowPayment.setBankSerial(transLogShortInfoBo.getBizSerial());
            overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
            overFlowPayment.setChargeUpId(sdRefundChargeUpSubmitReq.getOperator());
            overFlowPayment.setTransAmount(sdRefundChargeUpSubmitReq.getAmount());
            overFlowPayment.setOverFlowAmount(sdRefundChargeUpSubmitReq.getAmount());
            overFlowPayment.setTransDate(date);
            overFlowPayment.setAbstr(sdRefundChargeUpSubmitReq.getRemark());
            overFlowPayment.setChannel(converterChannel(transLogShortInfoBo.getMerchId(), transLogShortInfoBo.getUid()));
            overFlowPayment.setChargeUpDate(date);
            overFlowPayment.setRepayUid(transLogShortInfoBo.getUid());
            return overFlowPayment;
        }).collect(Collectors.toList());
        overFlowPaymentService.saveOverFlowPayment(overFlowPayments, chargeSubTypeEnum);
    }

    public String converterChannel(String merchId, String uid) {
        if (StringUtils.isBlank(merchId)) {
            log.info("渠道转换为" + DOCKING_DEDUCT_CHANNEL);
            return DOCKING_DEDUCT_CHANNEL;
        } else {
            String channel = workOrderCommonService.buildChannel(uid, merchId, null, SHUHE);
            log.info("渠道转换为" + channel);
            return channel;
        }
    }

    private boolean checkMaskRole() {
        String userOrg = manualDeductCommonService.getUserOrg(ReqTypeEnum.MANUAL_DEDUCT);
        return OperatorGroupEnum.collection.name().equals(userOrg);
    }

    /**
     * controlType:UN_FREEZE 解控,无需校验流水是否已管控,状态是否锁单中
     * FREEZE 已废弃,此处做兼容,若表中无该状态,代码可删除兼容逻辑
     *
     * @param controlReq
     * @return
     */
    public OverFlowControlResp overFlowControl(OverFlowControlReq controlReq) {
        String controlType = controlReq.getControlType();
        String desc = controlReq.getDesc();
        String operator = controlReq.getOperator();
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(controlReq.getBankSerials());
        List<ChargeUpUpdateLog> updateLogs = new ArrayList<>();
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        overFlowPayments.forEach(overFlowPayment -> {
            if (!OverFlowStatusEnum.UN_FREEZE.name().equals(controlType)) {
                if (controlTypes.contains(overFlowPayment.getFlowStatus())) {
                    log.warn("流水管控,已管控流水号:{},流水状态:{},管控状态:{}", overFlowPayment.getBankSerial(), overFlowPayment.getStatus(), overFlowPayment.getFlowStatus());
                    throw new CjjClientException(ChargeUpConstants.CONTROL_TYPE_CONFIGED_CODE, String.format(ChargeUpConstants.CONTROL_TYPE_CONFIGED_MESSAGE, overFlowPayment.getBankSerial()));
                }

                if (ChargeUpStatusEnum.getProcessingStatus().contains(overFlowPayment.getStatus())) {
                    log.warn("流水管控,锁单流水号:{},流水状态:{}", overFlowPayment.getBankSerial(), overFlowPayment.getStatus());
                    throw new CjjClientException(ChargeUpConstants.CONTROL_TYPE_LOCKED_CODE, String.format(ChargeUpConstants.CONTROL_TYPE_LOCKED_MESSAGE, overFlowPayment.getBankSerial()));
                }
            }

            String remark = overFlowPayment.getRemark();
            String flowStatus = overFlowPayment.getFlowStatus();
            // 流水管控状态,异常描述更新
            overFlowPayment.setFlowStatus(controlType);
            overFlowPayment.setRemark(desc);
            overFlowPayment.setControlEffectDate(getEffectDate(controlReq));
            // 溢缴款管控状态变更记录
            ChargeUpUpdateLog log = bulidFlowStatusUpdateLog(overFlowPayment.getBankSerial(), operator, flowStatus, controlType, controlTypes.contains(controlType));
            updateLogs.add(log);
            // 管控时记录异常描述
            if (controlTypes.contains(controlType)) {
                ChargeUpUpdateLog remarkLog = bulidRemarkUpdateLog(overFlowPayment.getBankSerial(), remark, operator, desc);
                updateLogs.add(remarkLog);
            }
        });

        if (CollectionUtils.isNotEmpty(overFlowPayments)) {
            overFlowPaymentService.batchUpdate(overFlowPayments);
            chargeUpUpdateLogService.batchInsert(updateLogs);
        }
        return OverFlowControlResp.builder().resultMsg(Constants.SUCCESS).build();
    }

    private Date getEffectDate(OverFlowControlReq controlReq) {
        if (controlReq.getEffectDate() != null) {
            return controlReq.getEffectDate();
        } else if (controlReq.getEffectDay() != null) {
            return DateUtil.currentDateAddDay(DateUtil.getStartOfToday(), controlReq.getEffectDay());
        }
        return null;
    }

    /**
     * 管控状态配置
     *
     * @return
     */
    public List<String> controlTypeList() {
        List<String> controlTypeEnumsConfig = configs.getControlTypeEnumsConfig();
        controlTypeEnumsConfig.removeIf(str -> OverFlowStatusEnum.FREEZE.name().equals(str));
        return controlTypeEnumsConfig;
    }

    /**
     * 溢缴款管控状态变更记录
     *
     * @param bankSerial
     * @param operator
     * @param controlType
     * @return
     */
    private ChargeUpUpdateLog bulidFlowStatusUpdateLog(String bankSerial, String operator, String controlType, String reqControl, boolean isControl) {
        ChargeUpUpdateLog log = new ChargeUpUpdateLog();
        log.setBankSerial(bankSerial);
        log.setStatus(EditStatusEnum.DONE.name());
        log.setOperator(operator);
        log.setBeforeUpdateValue(getBeforeControlValue(controlType, isControl));
        log.setAfterUpdateValue(getAfterControlValue(reqControl, isControl));
        log.setUpdateParameter(FLOW_STATUS);
        return log;
    }

    private String getBeforeControlValue(String controlType, boolean isControl) {
        if (isControl) {
            return "";
        }
        return controlType;
    }

    private String getAfterControlValue(String reqControl, boolean isControl) {
        if (isControl) {
            return reqControl;
        }
        return "";
    }

    /**
     * 溢缴款管控异常描述变更记录
     *
     * @param bankSerial
     * @param operator
     * @param desc
     * @return
     */
    private ChargeUpUpdateLog bulidRemarkUpdateLog(String bankSerial, String remark, String operator, String desc) {
        ChargeUpUpdateLog log = new ChargeUpUpdateLog();
        log.setBankSerial(bankSerial);
        log.setStatus(EditStatusEnum.DONE.name());
        log.setOperator(operator);
        log.setBeforeUpdateValue(remark);
        log.setAfterUpdateValue(desc);
        log.setUpdateParameter(REMARK);
        return log;
    }

    /**
     * 溢缴款信息修改回调
     *
     * @param flowplusWorkOrderMsg 回调信息
     */
    public void onReceiveFlowPlusMessageChargeUpInfoUpdate(FlowplusWorkOrderMsg flowplusWorkOrderMsg) {
        // 获取结果
        // 变更结果
        String workOrderNo = flowplusWorkOrderMsg.getWorkOrderNo();
        // 获取工单
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = chargeUpProxy.queryWorkOrderByWorkOrderNo(workOrderNo);
        List<ChargeUpInfoUpdatePending> chargeUpInfoUpdatePendingList = chargeUpProxy.findAllByWorkOrderNo(workOrderNo);
        if (Objects.isNull(chargeUpInfoUpdateWorkOrder) || CollectionUtils.isEmpty(chargeUpInfoUpdatePendingList)) {
            log.warn("挂账工单不存在,请核对!{}", workOrderNo);
            Checker.throwClientException("挂账工单不存在！请核对！" + workOrderNo);
        }
        try {
            distributedLock.lock(Constants.CHARGE_UP_UPDATE_LOCK_PRE + workOrderNo);
            List<String> statusList = Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name());
            if (statusList.contains(chargeUpInfoUpdateWorkOrder.getStatus())) {
                log.info("该挂帐工单已被处理！{}", workOrderNo);
                return;
            }
            try {
                String status = flowplusWorkOrderMsg.getStatus();
                WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(status);
                switch (workOrderStatusEnum) {
                    case SUCCESS:
                        log.info("工单已成功结案，工单号:{}", workOrderNo);
                        chargeUpProxy.updateChargeUpUpdateWorkOrder(workOrderNo, workOrderStatusEnum.name(), null);
                        startEditChargeUpRecordInfo(chargeUpInfoUpdateWorkOrder, chargeUpInfoUpdatePendingList, flowplusWorkOrderMsg.getOperatorUid());
                        break;
                    case EXPIRED:
                        log.info("挂账工单审批已过期,工单号:{}", workOrderNo);
                        endChargeUpUpdateWorkOrder(workOrderNo, workOrderStatusEnum.name(), "工单审批过期", chargeUpInfoUpdatePendingList);
                        break;
                    case REJECTED:
                        log.info("挂账工单被踢腿,工单号:{}", workOrderNo);
                        endChargeUpUpdateWorkOrder(workOrderNo, workOrderStatusEnum.name(), flowplusWorkOrderMsg.getRejectReason(), chargeUpInfoUpdatePendingList);
                        break;
                    default:
                        log.error("挂帐工单[{}]状态{}非法", workOrderNo, workOrderStatusEnum.name());
                        break;
                }
            } catch (Exception e) {
                log.error("挂账信息修改工单审批回调执行异常:{}", workOrderNo);
                endChargeUpUpdateWorkOrder(workOrderNo, WorkOrderStatusEnum.EXCEPTION.name(), "异常", chargeUpInfoUpdatePendingList);

            }
        } finally {
            distributedLock.unlock(Constants.CHARGE_UP_UPDATE_LOCK_PRE + workOrderNo);
        }
    }

    private void startEditChargeUpRecordInfo(ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder, List<ChargeUpInfoUpdatePending> chargeUpInfoUpdatePendingList, String operatorUid) {
        final String department = getDepartment(operatorUid);
        int sum = chargeUpInfoUpdatePendingList.stream().mapToInt(pending -> this.startEditChargeUpRecord(pending, department)).sum();
        // 修改状态
        WorkOrderStatusEnum workOrderStatusEnum = transToWorkOrderStatus(sum, chargeUpInfoUpdateWorkOrder.getUpdateCount());
        chargeUpProxy.updateChargeUpUpdateWorkOrder(chargeUpInfoUpdateWorkOrder.getWorkOrderNo(), workOrderStatusEnum.name(), null);
    }

    /**
     * 获取操作人部门
     *
     * @param operatorUid 操作人uid
     * @return 部门名称
     */
    private String getDepartment(String operatorUid) {
        if (StringUtils.isBlank(operatorUid)) {
            return null;
        }
        try {
            return Optional.ofNullable(innerSsoVoFeignClientProxy.getUserOrg(operatorUid))
                    .map(Org::getPathLabel)
                    .orElse(null);
        } catch (Exception e) {
            log.warn("获取操作人[{}]组织部门信息失败，将继续执行挂账修改流程", operatorUid, e);
            return null;
        }
    }

    private WorkOrderStatusEnum transToWorkOrderStatus(int sum, Integer updateCount) {
        if (sum == updateCount) {
            return WorkOrderStatusEnum.FINISHED;
        } else if (sum == 0) {
            return WorkOrderStatusEnum.FAIL;
        } else {
            return WorkOrderStatusEnum.PART_FINISHED;
        }
    }

    private int startEditChargeUpRecord(ChargeUpInfoUpdatePending chargeUpInfoUpdatePending, String department) {
        try {
            EditChargeUpRecordReqBO editChargeUpRecordReqBO = convertEditChargeUpRecordReqFromJson(chargeUpInfoUpdatePending, department);
            chargeUpTransactionService.startEditChargeUpRecordInfo(editChargeUpRecordReqBO);
            chargeUpProxy.updateChargeUpInfoUpdatePending(chargeUpInfoUpdatePending.getWorkNo(), chargeUpInfoUpdatePending.getBankSerial(), ChargeUpUpdateStatusEnum.DONE.name(), null);
            return 1;
        } catch (Exception e) {
            log.error("修改挂账记录异常,workOrder[{}], bankSerial[{}]", chargeUpInfoUpdatePending.getWorkNo(), chargeUpInfoUpdatePending.getBankSerial(), e);
            chargeUpProxy.updateChargeUpInfoUpdatePending(chargeUpInfoUpdatePending.getWorkNo(), chargeUpInfoUpdatePending.getBankSerial(), ChargeUpUpdateStatusEnum.FAILED.name(), e.getMessage());
            return 0;
        } finally {
            // 解锁
            overFlowPaymentService.unlockEditingStatus(chargeUpInfoUpdatePending.getBankSerial());
        }

    }

    private EditChargeUpRecordReqBO convertEditChargeUpRecordReqFromJson(ChargeUpInfoUpdatePending chargeUpInfoUpdatePending, String department) {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = JSON.parseObject(chargeUpInfoUpdatePending.getRequest(), EditChargeUpRecordReqBO.class);
        if (editChargeUpRecordReqBO != null) {
            editChargeUpRecordReqBO.setWorkOrderNo(chargeUpInfoUpdatePending.getWorkNo());
            editChargeUpRecordReqBO.setDepartment(department);
        }
        return editChargeUpRecordReqBO;
    }

    /**
     * 结束挂账工单
     *
     * @param workOrderNo                   workOrderNo
     * @param workOrderStatusEnum           workOrderStatusEnum
     * @param message                       消息
     * @param chargeUpInfoUpdatePendingList chargeUpInfoUpdatePendingList
     */
    public void endChargeUpUpdateWorkOrder(String workOrderNo, String workOrderStatusEnum, String message, List<ChargeUpInfoUpdatePending> chargeUpInfoUpdatePendingList) {
        chargeUpProxy.updateChargeUpUpdateWorkOrder(workOrderNo, workOrderStatusEnum, message);
        chargeUpProxy.updateChargeUpInfoUpdatePending(workOrderNo, null, ChargeUpUpdateStatusEnum.FAILED.name(), message);
        // 解锁
        chargeUpInfoUpdatePendingList.stream().map(ChargeUpInfoUpdatePending::getBankSerial).forEach(overFlowPaymentService::unlockEditingStatus);
    }

    /**
     * 获取挂账渠道类型
     *
     * @param channel channel
     * @return String
     */
    public String geChargeUpChannelType(String channel) {
        List<String> onlineChannels = chargeUpTransactionService.getOnlineRepayAccounts();
        return onlineChannels.contains(channel) ? RepayTypeEnum.ONLINE.name() : RepayTypeEnum.OFFLINE.name();
    }

    /**
     * 匹配挂账工单
     *
     * @param externalData externalData
     */
    public void chargeUpMatchRepayOrder(String externalData) {
        ExternalData data = new ExternalData();
        if (StringUtils.isNotBlank(externalData)) {
            data = new Gson().fromJson(externalData, ExternalData.class);
        }
        Integer limit = Objects.nonNull(data.getLimit()) ? data.getLimit() : NegotiateConstants.CANCEL_LIMIT;
        Integer startId = Objects.nonNull(data.getStartId()) ? data.getStartId() : 0;
        Integer successCount = 0;
        Integer failCount = 0;
        Integer total = 0;

        while (true) {
            List<OverFlowPayment> records = overFlowPaymentService.queryData(limit, startId);
            if (CollectionUtils.isEmpty(records)) {
                log.info("批量取消协商还款申请结束,总数{},成功数{}, 失败数{}", total, successCount, failCount);
                break;
            }
            int size = records.size();
            startId = records.get(size - 1).getId();
            total += size;
            for (OverFlowPayment record : records) {
                if (matchRepayOrder(record)) {
                    successCount++;
                } else {
                    failCount++;
                }
            }

        }
    }

    /**
     * 匹配挂账工单
     *
     * @param overFlowPayment overFlowPayment
     * @return boolean
     */
    public boolean matchRepayOrder(OverFlowPayment overFlowPayment) {
        try {
            boolean repayOrder = chargeUpTransactionService.matchRepayOrder(overFlowPayment.getAbstr(), overFlowPayment);
            OverFlowPayment updateOverFlowPayment = new OverFlowPayment();
            updateOverFlowPayment.setId(overFlowPayment.getId());
            updateOverFlowPayment.setRepayOrderNo(overFlowPayment.getRepayOrderNo());
            updateOverFlowPayment.setRepayUid(overFlowPayment.getRepayUid());
            if (repayOrder) {
                log.info("匹配成功，更新数据,bankSerial{}, repayOrder{}, repayUid{}", overFlowPayment.getBankSerial(), overFlowPayment.getRepayOrderNo(), overFlowPayment.getRepayUid());
                return overFlowPaymentMapper.updateByPrimaryKeySelective(overFlowPayment) > 0;
            } else {
                return false;
            }

        } catch (Exception e) {
            return false;
        }
    }

}
