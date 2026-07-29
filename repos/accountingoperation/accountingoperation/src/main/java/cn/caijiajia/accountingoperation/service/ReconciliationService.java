package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.ReconciliationExcelBO;
import cn.caijiajia.accountingoperation.common.constants.ReconciliationDifferencesTypesEnum;
import cn.caijiajia.accountingoperation.common.constants.ReconciliationTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.RefundType;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.OnlineBankingRecordDto;
import cn.caijiajia.accountingoperation.common.dto.ReconciliationRecord;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.OnlineBankStatementQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OperatorLogQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ReconciliationRecordQueryResp;
import cn.caijiajia.accountingoperation.common.resp.SubmitUploadResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.excel.ExcelService;
import cn.caijiajia.accountingoperation.mapper.*;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.hbloandeal.common.enums.DeductType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.reconciliation.common.recondiff.ReconDiffDetail;
import cn.caijiajia.reconciliation.common.req.ClearReconDiffDetailReq;
import cn.caijiajia.reconciliation.common.resp.ClearReconDiffDetailResp;
import cn.caijiajia.reconciliation.feignclient.ReconciliationFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReconciliationService {

    public static final String MANUAL_CHARGE_OFF = "MANUAL_CHARGE_OFF";
    @Autowired
    private ExcelService excelService;
    @Autowired
    private ReconciliationMapper reconciliationMapper;
    @Autowired
    private OnlineBankingRecordMapper onlineBankingRecordMapper;
    @Autowired
    private ReconciliationOperationLogMapper operationLogMapper;
    @Autowired
    private ReconciliationVarianceDetailsMapper varianceDetailsMapper;
    @Autowired
    private WorkOrderRepayReverseMapper workOrderRepayReverseMapper;
    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;
    @Autowired
    private OfflineRepayWorkOrderMapper offlineRepayWorkOrderMapper;
    @Autowired
    private RefundMapper refundMapper;
    @Autowired
    private ChargeOffTransLogMapper chargeOffTransLogMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private ReconciliationFeignClient reconciliationFeignClient;
    @Autowired
    private OfflineRepayPlanDeductStatusMapper offlineRepayPlanDeductStatusMapper;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ChargeUpService chargeUpService;
    @Autowired
    private ChargeOffWorkOrderMapper chargeOffWorkOrderMapper;

    public ReconciliationRecordQueryResp queryReconciliationRecords(ReconciliationRecordQueryReq queryReq) {
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.setOrderByClause("business_date desc");
        ReconciliationExample.Criteria criteria = reconciliationExample.createCriteria();
        criteria.andReconciliationTypeEqualTo(queryReq.getReconciliationType());
        String yesterday = LocalDate.now().minusDays(1L).format(DateTimeFormatter.ofPattern(DateUtil.NYR));
        if (StringUtils.isNoneBlank(queryReq.getTransferStartDate(), queryReq.getTransferEndDate())) {
            criteria.andBusinessDateBetween(queryReq.getTransferStartDate(), queryReq.getTransferEndDate());
        } else {
            criteria.andBusinessDateEqualTo(yesterday);
        }
        if (queryReq.getReconciliationResult() != null) {
            criteria.andReconciliationResultEqualTo(queryReq.getReconciliationResult());
        }
        if (queryReq.getReconciliationStatus() != null) {
            criteria.andReconciliationStatusEqualTo(queryReq.getReconciliationStatus());
        }
        PageHelper.startPage(queryReq.getPageNum(), queryReq.getPageSize());
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        PageInfo<Reconciliation> pageInfo = PageInfo.of(reconciliations);
        List<ReconciliationRecord> records = pageInfo.getList().stream().map(r -> {
            ReconciliationRecord record = new ReconciliationRecord();
            BeanUtils.copyProperties(r, record);
            record.setId(r.getId().toString());
            return record;
        }).collect(Collectors.toList());
        return new ReconciliationRecordQueryResp(records, pageInfo.getTotal(), pageInfo.getPages());
    }

    public void uploadOnlineBankStatements(MultipartFile multipartFile, String reconciliationNo) throws IOException {
        try {
            distributedLock.lock(reconciliationNo);

            if (multipartFile.isEmpty()) {
                throw new CjjClientException(12001, "上传的文件为空！");
            }
            ReconciliationExample reconciliationExample = new ReconciliationExample();
            reconciliationExample.createCriteria().andReconciliationNoEqualTo(reconciliationNo);
            List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
            if (CollectionUtils.isEmpty(reconciliations)) {
                throw new CjjClientException(12001, "没有找到对账主体");
            }
            Reconciliation reconciliation = reconciliations.get(0);
            if (!UploadFileStatusEnum.NOT_UPLOADED.getCode().equals(reconciliation.getUploadFileStatus())) {
                throw new CjjClientException(12001, "网银文件已经上传过了！");
            }
            String transferDate = reconciliation.getBusinessDate();
            //先删除以前的
            OnlineBankingRecordExample example = new OnlineBankingRecordExample();
            example.createCriteria().andReconciliationNoEqualTo(reconciliationNo);
            onlineBankingRecordMapper.deleteByExample(example);
            int maxSize = configs.getReconciliationExcelMaxSize();
            List<ReconciliationExcelBO> list = excelService.readExcel(multipartFile.getInputStream(), ReconciliationExcelBO.class,
                    maxSize, true);
            List<String> serialNumbers = new ArrayList<>();
            StringBuilder builder = new StringBuilder();
            List<OnlineBankingRecord> bankingRecordList = list.stream().map(r -> {
                builder.delete(0, builder.length());
                r.setTransferDate(r.getTransferDate().split("\\.")[0]);
                r.setTransferTime(r.getTransferTime().split("\\.")[0]);
                onlineBankRecordCheck(transferDate, serialNumbers, builder, r);
                r.setErrorMsg(builder.toString());
                OnlineBankingRecord onlineBankingRecord = new OnlineBankingRecord();
                onlineBankingRecord.setReconciliationNo(reconciliationNo);
                onlineBankingRecord.setSerialNumber(r.getSerialNumber());
                onlineBankingRecord.setTransferDate(r.getTransferDate());
                onlineBankingRecord.setTransferTime(r.getTransferTime());
                onlineBankingRecord.setTransferAmount(yuanToCent(r.getTransferAmount()));
                onlineBankingRecord.setStatus("SUCCESS");
                if (StringUtils.isNotBlank(r.getErrorMsg())) {
                    onlineBankingRecord.setStatus("FAIL");
                    onlineBankingRecord.setErrorMsg(r.getErrorMsg());
                }
                return onlineBankingRecord;
            }).collect(Collectors.toList());
            onlineBankingRecordMapper.batchInsert(bankingRecordList);
        } catch (Exception e) {
            log.error("reconciliationNo:{},网银流水上传异常:{}", reconciliationNo, e.getMessage());
        } finally {
            distributedLock.unlock(reconciliationNo);
        }
    }

    private void onlineBankRecordCheck(String transferDate, List<String> serialNumbers, StringBuilder builder, ReconciliationExcelBO r) {
        //判断流水号以前是否在以前对过账的记录中出现过
        int sum = onlineBankingRecordMapper.checkSerialNumberUsed(r.getSerialNumber(), UploadFileStatusEnum.UPLOADED.getCode());
        if (sum > 0) {
            builder.append("流水号存在已对账网银记录中;");
        }
        if (StringUtils.isNotBlank(r.getSerialNumber())) {
            if (serialNumbers.contains(r.getSerialNumber())) {
                builder.append("该流水号重复;");
            } else {
                serialNumbers.add(r.getSerialNumber());
            }
        }
        builder.append(r.getErrorMsg() == null ? "" : r.getErrorMsg());
        //校验日期格式
        if (StringUtils.isNotBlank(r.getTransferDate())) {
            if (!r.getTransferDate().equals(transferDate)) {
                builder.append("转账日期不等于对账主体的转账日期;");
            }
            if (DateUtil.convert2Date(r.getTransferDate(), DateUtil.NYR) == null) {
                builder.append("转账日期格式不正确;");
            }
        }
        if (StringUtils.isNotBlank(r.getTransferTime())) {
            try {
                LocalTime.parse(r.getTransferTime(), DateTimeFormatter.ofPattern("HHmmss"));
            } catch (Exception e) {
                builder.append("转账时间格式不正确;");
            }
        }
        if (StringUtils.isNotBlank(r.getTransferAmount())) {
            if (!AccountingOperationUtil.isNumber(r.getTransferAmount())) {
                builder.append("金额格式不正确;");
            }
        }
    }

    public OnlineBankStatementQueryResp queryOnlineBankStatements(OnlineBankStatementQueryReq queryReq) {
        OnlineBankingRecordExample recordExample = new OnlineBankingRecordExample();
        OnlineBankingRecordExample.Criteria criteria = recordExample.createCriteria();
        criteria.andReconciliationNoEqualTo(queryReq.getReconciliationNo());
        if (queryReq.isOlnyFail()) {
            criteria.andStatusEqualTo("FAIL");
        }
        PageHelper.startPage(queryReq.getPageNum(), queryReq.getPageSize());
        List<OnlineBankingRecord> onlineBankingRecords = onlineBankingRecordMapper.selectByExample(recordExample);
        PageInfo<OnlineBankingRecord> recordPageInfo = PageInfo.of(onlineBankingRecords);
        List<OnlineBankingRecordDto> onlineBankingRecordDtos = recordPageInfo.getList().stream().map(o -> {
            OnlineBankingRecordDto onlineBankingRecordDto = new OnlineBankingRecordDto();
            BeanUtils.copyProperties(o, onlineBankingRecordDto);
            return onlineBankingRecordDto;
        }).collect(Collectors.toList());
        OnlineBankStatementQueryResp statementQueryResp = new OnlineBankStatementQueryResp();
        statementQueryResp.setOnlineBankingRecordDtos(onlineBankingRecordDtos);
        if (queryReq.isOlnyFail()) {
            statementQueryResp.setErrorCount((int) recordPageInfo.getTotal());
        } else {
            int count = onlineBankingRecordMapper.selectCountByStatus(queryReq.getReconciliationNo(), "FAIL");
            statementQueryResp.setErrorCount(count);
        }
        statementQueryResp.setTotalCount(recordPageInfo.getTotal());
        statementQueryResp.setTotalPages(recordPageInfo.getPages());
        return statementQueryResp;
    }

    @Transactional(transactionManager = "transactionManager0")
    public void deleteOnlineBankStatements(OnlineBankStatementDeleteReq queryReq) {
        OnlineBankingRecordExample example = new OnlineBankingRecordExample();
        example.createCriteria().andIdIn(queryReq.getIds());
        List<OnlineBankingRecord> onlineBankingRecords = onlineBankingRecordMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(onlineBankingRecords)) {
            //插入操作日志
            //删除记录
            queryReq.getIds().forEach(i -> onlineBankingRecordMapper.deleteByPrimaryKey(i));
            StringBuilder builder = new StringBuilder("删除网银记录！网银流水号为：");
            onlineBankingRecords.forEach(o -> builder.append(o.getSerialNumber()).append(","));
            //插入操作日志
            builder.deleteCharAt(builder.lastIndexOf(","));
            insertOperationLog(onlineBankingRecords.get(0).getReconciliationNo(), queryReq.getOperator(), queryReq.getDepartment(),
                    builder.toString());
        }
    }

    @Transactional(transactionManager = "transactionManager0")
    public SubmitUploadResp submitUploadOnlineBankStatements(SubmitUploadReq submitUploadReq) {
        //校验一对账主体是否已经上传过
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.createCriteria().andReconciliationNoEqualTo(submitUploadReq.getReconciliationNo())
                .andUploadFileStatusEqualTo(UploadFileStatusEnum.NOT_UPLOADED.getCode());
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        if (CollectionUtils.isEmpty(reconciliations)) {
            log.warn("该条对账记录的网银文件已经上传了! 对账序列号：{}", submitUploadReq.getReconciliationNo());
            throw new CjjClientException(12001, "该条对账记录的网银文件已经上传过了！！");
        }
        List<OnlineBankingRecord> onlineBankingList = new ArrayList<>();
        SubmitUploadResp result = checkOnlineBankStatements(submitUploadReq.getReconciliationNo(), onlineBankingList);
        if (result != null) {
            return result;
        }
        //更新对账记录变为已上传
        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setId(reconciliations.get(0).getId());
        reconciliation.setReconciliationPartyNumber(onlineBankingList.size());
        reconciliation.setReconciliationPartyTotalAmount(onlineBankingList.stream().mapToLong(OnlineBankingRecord::getTransferAmount).sum());
        reconciliation.setUploadFileStatus(UploadFileStatusEnum.UPLOADED.getCode());
        reconciliationMapper.updateByPrimaryKeySelective(reconciliation);
        //增加操作日志
        insertOperationLog(submitUploadReq.getReconciliationNo(),
                submitUploadReq.getOperator(), submitUploadReq.getDepartment(), "上传网银文件");
        return SubmitUploadResp.builder().isPass(true).build();
    }

    private SubmitUploadResp checkOnlineBankStatements(String reconciliationNo, List<OnlineBankingRecord> recordList) {
        OnlineBankingRecordExample example = new OnlineBankingRecordExample();
        OnlineBankingRecordExample.Criteria criteria = example.createCriteria();
        criteria.andReconciliationNoEqualTo(reconciliationNo);
        //校验上传网银文件的记录条数是否为0
        recordList.addAll(onlineBankingRecordMapper.selectByExample(example));
        if (CollectionUtils.isEmpty(recordList)) {
            return SubmitUploadResp.builder().isPass(false).msg("上传的网银记录条数必须大于0！").build();
        }
        long count = recordList.stream().filter(o -> "FAIL".equals(o.getStatus())).count();
        if (count > 0) {
            return SubmitUploadResp.builder().isPass(false).msg("上传的网银数据里有错误,请检查！").build();
        }
        //检查上传的记录中流水号是否有和以前的流水号重复
        for (OnlineBankingRecord onlineBankingRecord : recordList) {
            String serialNumber = onlineBankingRecord.getSerialNumber();
            int sum = onlineBankingRecordMapper.checkSerialNumberUsed(serialNumber, UploadFileStatusEnum.UPLOADED.getCode());
            if (sum > 0) {
                return SubmitUploadResp.builder().isPass(false).msg("存在已经上传过的网银数据，流水号：" + serialNumber).build();
            }
        }
        return null;
    }

    private void insertOperationLog(String reconciliationNo, String operator, String department, String content) {
        ReconciliationOperationLog operationLog = new ReconciliationOperationLog();
        operationLog.setReconciliationNo(reconciliationNo);
        operationLog.setOperationContent(content);
        operationLog.setOperator(operator);
        operationLog.setDepartment(department);
        operationLogMapper.insertSelective(operationLog);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void clearReconciliationResult(ClearReconciliationResultReq clearResultReq) {
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.createCriteria().andReconciliationNoEqualTo(clearResultReq.getReconciliationNo());
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        if (CollectionUtils.isEmpty(reconciliations)) {
            throw new CjjClientException(12001, "没有找对账主体,对账编号：" + clearResultReq.getReconciliationNo());
        }
        String reconciliationDate = reconciliations.get(0).getReconciliationDate();
        if (StringUtils.isBlank(reconciliationDate) || !LocalDate.now()
                .isEqual(LocalDate.parse(reconciliationDate, DateTimeFormatter.ofPattern(DateUtil.NYR)))) {
            throw new CjjClientException(12001, "只有对完帐当天内才可以清批重跑；对账编号：" + clearResultReq.getReconciliationNo());
        }
        String reconciliationNo = clearResultReq.getReconciliationNo();
        OnlineBankingRecordExample onlineBankingRecordExample = new OnlineBankingRecordExample();
        onlineBankingRecordExample.createCriteria().andReconciliationNoEqualTo(reconciliationNo);
        //删除以前的网银文件记录
        onlineBankingRecordMapper.deleteByExample(onlineBankingRecordExample);
        //先清除以前的对账结果
        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setReconciliationNo(reconciliationNo);
        reconciliation.setUploadFileStatus(UploadFileStatusEnum.NOT_UPLOADED.getCode());
        reconciliation.setReconciliationStatus(ReconciliationStatusEnum.UNRECONCILED.getCode());
        reconciliationMapper.updateClearReconciliation(reconciliation);
        //清除对账差异明细
        ReconciliationVarianceDetailsExample varianceDetailsExample = new ReconciliationVarianceDetailsExample();
        varianceDetailsExample.createCriteria().andReconciliationNoEqualTo(reconciliationNo);
        varianceDetailsMapper.deleteByExample(varianceDetailsExample);
        //操作日志
        insertOperationLog(reconciliationNo, clearResultReq.getOperator(), clearResultReq.getDepartment(), "执行了清批重跑！");
        //同步
        synchClearReconciliationResult(reconciliation);
    }

    public List<OperatorLogQueryResp> queryOperatorLog(OperatorLogQueryReq operatorLogQueryReq) {
        ReconciliationOperationLogExample operationLogExample = new ReconciliationOperationLogExample();
        operationLogExample.setOrderByClause("created_at desc");
        operationLogExample.createCriteria().andReconciliationNoEqualTo(operatorLogQueryReq.getReconciliationNo());
        List<ReconciliationOperationLog> reconciliationOperationLogs = operationLogMapper.selectByExampleWithBLOBs(operationLogExample);
        return reconciliationOperationLogs.stream().map(r -> {
            OperatorLogQueryResp operatorLogQueryResp = new OperatorLogQueryResp();
            BeanUtils.copyProperties(r, operatorLogQueryResp);
            operatorLogQueryResp.setCreateTime(DateUtil.convert2Str(r.getCreatedAt(), DateUtil.PATTERN_ALL));
            return operatorLogQueryResp;
        }).collect(Collectors.toList());
    }

    public void generateReconciliationRecords() {
        String businessDate = LocalDate.now().minusDays(1L).format(DateTimeFormatter.ofPattern(DateUtil.NYR));
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.createCriteria().andBusinessDateEqualTo(businessDate)
                .andReconciliationTypeEqualTo(ReconciliationTypeEnum.ACCOUNT_CHARGE_UP_ON_PUBLIC.name());
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        if (CollectionUtils.isNotEmpty(reconciliations)) {
            log.info("{}的对公对账记录已经生成过了！", businessDate);
            return;
        }
        Date yesterdayDateTime = Date.from(LocalDate.now().minusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        Date todayDateTime = Date.from(LocalDate.now().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
        overFlowPaymentExample.createCriteria().andChannelIn(chargeUpService.getPublicRepayAccounts())
                .andTransDateGreaterThanOrEqualTo(yesterdayDateTime).andTransDateLessThan(todayDateTime);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(overFlowPaymentExample);
        long totalAmount = overFlowPayments.stream().mapToLong(o -> Optional.ofNullable(o.getTransAmount()).orElse(0)).sum();
        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setReconciliationType(ReconciliationTypeEnum.ACCOUNT_CHARGE_UP_ON_PUBLIC.name());
        reconciliation.setBusinessDate(businessDate);
        reconciliation.setReconciliationNo(UUID.randomUUID().toString());
        reconciliation.setUploadFileStatus(UploadFileStatusEnum.NOT_UPLOADED.getCode());
        reconciliation.setReconciledPartyNumber(overFlowPayments.size());
        reconciliation.setReconciledPartyTotalAmount(totalAmount);
        reconciliationMapper.insertSelective(reconciliation);
    }


    @Transactional(transactionManager = "transactionManager0")
    public void executeCorporateReconciliation(ExecuteReconciliationReq executeReconciliationReq) {
        String reconciliationNo = executeReconciliationReq.getReconciliationNo();
        Reconciliation reconciliation = checkCorporateReconciliationRecord(reconciliationNo);
        //把状态改为对账中
        Reconciliation updateReconciliation = new Reconciliation();
        updateReconciliation.setId(reconciliation.getId());
        updateReconciliation.setReconciliationStatus(ReconciliationStatusEnum.RECONCILING.getCode());
        reconciliationMapper.updateByPrimaryKeySelective(updateReconciliation);
        List<OverFlowPayment> overFlowPayments = new ArrayList<>();
        List<OnlineBankingRecord> onlineBankingRecords = new ArrayList<>();
        Map<String, Integer> chargeUpMap = new HashMap<>();
        Map<String, Integer> onlineBankMap = new HashMap<>();
        queryCorporateReconciliationData(reconciliation, overFlowPayments, onlineBankingRecords, chargeUpMap, onlineBankMap);
        executeReconciliation(reconciliation, overFlowPayments, chargeUpMap, onlineBankMap,
                ReconciliationDifferencesTypesEnum.CHARGE_UP_MORE_ONLINE_BANK_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.ONLINE_BANK_MORE_CHARGE_UP_LESS.getCode());
        updateReconciliationRecord(reconciliation, updateReconciliation);
        //插入操作日志
        insertOperationLog(reconciliationNo, executeReconciliationReq.getOperator(), executeReconciliationReq.getDepartment(),
                "执行了对账！");
    }

    @Transactional(transactionManager = "transactionManager0")
    public void privateReconciliation() {
        JSONObject zhihe = new JSONObject();
        Reconciliation reconciliation = checkAndGetReconciliation(zhihe, ReconciliationTypeEnum.ACCOUNT_CHARGE_UP_ON_PRIVATE);
        if (reconciliation == null) return;
        //清除远程差异详情
        synchClearReconciliationResult(reconciliation);
        List<OverFlowPayment> overFlowPayments = new ArrayList<>();
        List<WorkOrderRepayReverse> workOrderRepayReverses = new ArrayList<>();
        Map<String, Integer> chargeUpMap = new HashMap<>();
        Map<String, Integer> repayReverseMap = new HashMap<>();
        queryPrivateReconciliationDate(zhihe, overFlowPayments, workOrderRepayReverses, chargeUpMap, repayReverseMap);
        executeReconciliation(reconciliation, overFlowPayments, chargeUpMap, repayReverseMap,
                ReconciliationDifferencesTypesEnum.CHARGE_UP_MORE_REPAY_REVERSE_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.REPAY_REVERSE_MORE_CHARGE_UP_LESS.getCode());
        reconciliationMapper.insertSelective(reconciliation);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void chargeOffReconciliationV2() {
        JSONObject zhihe = new JSONObject();
        Reconciliation reconciliation = checkAndGetReconciliation(zhihe, ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF);
        if (reconciliation == null) return;
        //清除远程的对账差异
        synchClearReconciliationResult(reconciliation);
        Date yesterdayDateTime = Date.from(LocalDate.now().minusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        Date todayDateTime = Date.from(LocalDate.now().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders = new ArrayList<>();
        List<WorkOrderRepayReverse> workOrderRepayReverses = new ArrayList<>();
        List<Refund> refunds = new ArrayList<>();
        Map<String, Integer> offlineRepayMap = new HashMap<>();
        Map<String, Integer> repayReverseMap = new HashMap<>();
        Map<String, Integer> refundsMap = new HashMap<>();
        Map<String, Integer> manualChargeOffMap = new HashMap<>();
        queryWorkOrderDataV2(yesterdayDateTime, todayDateTime, zhihe, offlineRepayWorkOrders, workOrderRepayReverses, refunds,
                offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap);
        List<ChargeOffTransLog> chargeOffTransLogs = new ArrayList<>();
        List<ChargeOffTransLog> refundChargeOffTransLogs = new ArrayList<>();
        Map<String, List<ChargeOffTransLog>> refundChargeOffMap = new HashMap<>();
        Map<String, Map<String, Integer>> chargeOffTransLogsMap = new HashMap<>();
        queryChargeOffDataV2(yesterdayDateTime, todayDateTime, zhihe, chargeOffTransLogs, refundChargeOffTransLogs, refundChargeOffMap,
                chargeOffTransLogsMap);
        List<ReconciliationVarianceDetails> varianceDetailsList = chargeOffReconciliationProcessV2(reconciliation,
                offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap, chargeOffTransLogsMap);
        //计算对账数据
        calculateReconciliationDataV2(reconciliation, offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap, chargeOffTransLogs,
                chargeOffTransLogsMap, varianceDetailsList);
        reconciliationMapper.insertSelective(reconciliation);
    }

    private void updateReconciliationRecord(Reconciliation reconciliation, Reconciliation updateReconciliation) {
        updateReconciliation.setReconciliationDate(reconciliation.getReconciliationDate());
        updateReconciliation.setReconciliationStatus(reconciliation.getReconciliationStatus());
        updateReconciliation.setReconciliationResult(reconciliation.getReconciliationResult());
        updateReconciliation.setDifferentNumber(reconciliation.getDifferentNumber());
        updateReconciliation.setDifferentAmount(reconciliation.getDifferentAmount());
        updateReconciliation.setReconciliationPartyNumber(reconciliation.getReconciliationPartyNumber());
        updateReconciliation.setReconciliationPartyTotalAmount(reconciliation.getReconciliationPartyTotalAmount());
        updateReconciliation.setReconciledPartyNumber(reconciliation.getReconciledPartyNumber());
        updateReconciliation.setReconciledPartyTotalAmount(reconciliation.getReconciledPartyTotalAmount());
        reconciliationMapper.updateByPrimaryKeySelective(updateReconciliation);
    }

    private Reconciliation checkCorporateReconciliationRecord(String reconciliationNo) {
        //查询对账记录
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.createCriteria().andReconciliationNoEqualTo(reconciliationNo);
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        Reconciliation reconciliation = reconciliations.get(0);
        //先判断是否为未对账
        if (!reconciliation.getReconciliationStatus().equals(0)) {
            log.warn("该条对账记录正在或已完成对账！！");
            throw new CjjClientException(12001, "该条对账记录正在或已完成对账！");
        }
        return reconciliation;
    }

    private void queryCorporateReconciliationData(Reconciliation reconciliation, List<OverFlowPayment> overFlowPayments,
                                                  List<OnlineBankingRecord> onlineBankingRecords, Map<String, Integer> chargeUpMap,
                                                  Map<String, Integer> onlineBankMap) {
        Date businessDate = DateUtil.convert2Date(reconciliation.getBusinessDate(), DateUtil.NYR);
        OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
        overFlowPaymentExample.createCriteria().andChannelIn(chargeUpService.getPublicRepayAccounts())
                .andTransDateGreaterThanOrEqualTo(businessDate).andTransDateLessThan(DateUtil.addHours(businessDate, 24));
        overFlowPayments.addAll(overFlowPaymentMapper.selectByExample(overFlowPaymentExample));
        OnlineBankingRecordExample recordExample = new OnlineBankingRecordExample();
        recordExample.createCriteria().andReconciliationNoEqualTo(reconciliation.getReconciliationNo());
        onlineBankingRecords.addAll(onlineBankingRecordMapper.selectByExample(recordExample));
        Map<String, Integer> queryChargeUpMap = overFlowPayments.stream()
                .collect(Collectors.toMap(o -> {
                    String bankSerial = o.getBankSerial();
                    if (StringUtils.isBlank(bankSerial)) {
                        throw new CjjClientException(12001, "挂帐记录的bankSerial为空！！id:" + o.getId());
                    }
                    return bankSerial;
                }, c -> Optional.ofNullable(c.getTransAmount()).orElse(0)));
        Map<String, Integer> queryOnlineBankMap = onlineBankingRecords.stream()
                .collect(Collectors.toMap(k -> {
                    String serial = k.getSerialNumber();
                    if (StringUtils.isBlank(serial)) {
                        throw new CjjClientException(12001, "网易记录的流水号为空！！id:" + k.getId());
                    }
                    return serial;
                }, o -> Optional.ofNullable(o.getTransferAmount()).orElse(0)));
        chargeUpMap.putAll(queryChargeUpMap);
        onlineBankMap.putAll(queryOnlineBankMap);
    }

    private void executeReconciliation(Reconciliation reconciliation, List<OverFlowPayment> overFlowPayments,
                                       Map<String, Integer> reconciledMap, Map<String, Integer> reconciliationMap,
                                       Integer reconciledMore,
                                       Integer reconciliationMore) {
        //进行比较
        List<ReconciliationVarianceDetails> varianceDetailsList = compareDataDifferences(reconciledMap, reconciliationMap,
                reconciliation, reconciledMore, reconciliationMore);
        Map<String, String> channelMap = overFlowPayments.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial,
                OverFlowPayment::getChannel));
        varianceDetailsList.forEach(v -> v.setRepayChannel(getChannelName(channelMap.get(v.getSerialNumber()))));
        long reconciliationAmount = reconciliationMap.values().stream().mapToLong(Integer::intValue).sum();
        long reconciledAmount = reconciledMap.values().stream().mapToLong(Integer::intValue).sum();
        long differentAmount = Math.abs(reconciliationAmount - reconciledAmount);
        processReconciliationResult(reconciliation, varianceDetailsList, differentAmount, reconciliationMap.size(), reconciliationAmount,
                reconciledMap.size(), reconciledAmount);
    }

    private void processReconciliationResult(Reconciliation reconciliation, List<ReconciliationVarianceDetails> varianceDetailsList,
                                             Long differentAmount, Integer reconciliationNumber, Long reconciliationTotalAmount,
                                             Integer reconciledNumber, Long reconciledTotalAmount) {
        reconciliation.setReconciliationDate(DateUtil.convert2Str(new Date(), DateUtil.NYR));
        reconciliation.setDifferentAmount(differentAmount);
        reconciliation.setDifferentNumber(varianceDetailsList.size());
        reconciliation.setReconciliationPartyNumber(reconciliationNumber);
        reconciliation.setReconciliationPartyTotalAmount(reconciliationTotalAmount);
        reconciliation.setReconciledPartyNumber(reconciledNumber);
        reconciliation.setReconciledPartyTotalAmount(reconciledTotalAmount);
        reconciliation.setReconciliationStatus(ReconciliationStatusEnum.RECONCILED.getCode());
        if (varianceDetailsList.size() == 0) {
            reconciliation.setReconciliationResult(ReconciliationResultEnum.CONSISTENT.getCode());
        } else {
            reconciliation.setReconciliationResult(ReconciliationResultEnum.INCONSISTENT.getCode());
            //插入差异
            varianceDetailsMapper.batchInsert(varianceDetailsList);
            //同步
            synchVarianceDetails(reconciliation, varianceDetailsList);
        }
    }

    private Reconciliation checkAndGetReconciliation(JSONObject zhihe, ReconciliationTypeEnum accountChargeUpOnPrivate) {
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        zhihe.putAll(jsonObject.getJSONObject("ZHIHE"));
        String businessDate = LocalDate.now().minusDays(1L).format(DateTimeFormatter.ofPattern(DateUtil.NYR));
        //查询非对公对账记录
        ReconciliationExample reconciliationExample = new ReconciliationExample();
        reconciliationExample.createCriteria().andBusinessDateEqualTo(businessDate)
                .andReconciliationTypeEqualTo(accountChargeUpOnPrivate.name());
        List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
        if (CollectionUtils.isNotEmpty(reconciliations)) {
            log.info("{}的{}已经对过账了！", businessDate, accountChargeUpOnPrivate.getName());
            return null;
        }
        String reconciliationNo = UUID.randomUUID().toString();
        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setReconciliationNo(reconciliationNo);
        reconciliation.setReconciliationType(accountChargeUpOnPrivate.name());
        reconciliation.setBusinessDate(businessDate);
        return reconciliation;
    }

    private void queryPrivateReconciliationDate(JSONObject zhihe, List<OverFlowPayment> overFlowPayments, List<WorkOrderRepayReverse> workOrderRepayReverses,
                                                Map<String, Integer> chargeUpMap, Map<String, Integer> repayReverseMap) {
        //先查询前一天的挂帐信息
        Date yesterdayDateTime = Date.from(LocalDate.now().minusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        Date todayDateTime = Date.from(LocalDate.now().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
        overFlowPaymentExample.createCriteria()
                .andChargeUpDateGreaterThanOrEqualTo(yesterdayDateTime).andChargeUpDateLessThan(todayDateTime)
                .andChannelNotIn(chargeUpService.getPublicRepayAccounts());
        overFlowPayments.addAll(overFlowPaymentMapper.selectByExample(overFlowPaymentExample));
        //然后查询冲销
        WorkOrderRepayReverseExample orderRepayReverseExample = new WorkOrderRepayReverseExample();
        orderRepayReverseExample.createCriteria().andAuditDateGreaterThanOrEqualTo(yesterdayDateTime).andAuditDateLessThan(todayDateTime)
                .andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode()).andStatusEqualTo(WorkOrderStatusEnum.FINISHED.name())
                .andDeductTypeNotEqualTo(DeductType.OFFLINE_REPAY.name());
        workOrderRepayReverses.addAll(workOrderRepayReverseMapper.selectByExample(orderRepayReverseExample));
        Map<String, Integer> queryChargeUpMap = overFlowPayments.stream().filter(o -> zhihe.get(o.getChannel()) == null)
                .collect(Collectors.toMap(OverFlowPayment::getBankSerial, c -> Optional.ofNullable(c.getTransAmount()).orElse(0)));
        Map<String, Integer> queryRepayReverseMap = workOrderRepayReverses.stream()
                .filter(w -> !w.getStagePlanNo().startsWith("JX") && !w.getStagePlanNo().startsWith("JA"))
                .collect(Collectors.groupingBy(w -> w.getWorkOrderNo() + w.getIncomeSerial(),
                        Collectors.summingInt(r -> Optional.ofNullable(r.getAmount()).orElse(0))));
        chargeUpMap.putAll(queryChargeUpMap);
        repayReverseMap.putAll(queryRepayReverseMap);
    }

    public List<ReconciliationVarianceDetails> chargeOffReconciliationProcessV2(Reconciliation reconciliation,
                                                                                Map<String, Integer> offlineRepayMap,
                                                                                Map<String, Integer> repayReverseMap,
                                                                                Map<String, Integer> refundsMap,
                                                                                Map<String, Integer> manualChargeOffMap,
                                                                                Map<String, Map<String, Integer>> chargeOffTransLogsMap) {
        List<ReconciliationVarianceDetails> varianceDetailsList = new ArrayList<>();
        //线下还款和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name())
                , offlineRepayMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        //还款冲销和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.REPAY_REVERSE.name()),
                repayReverseMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        //系统退款和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.SYSTEM_REFUND.name()),
                refundsMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        //人工销账对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(MANUAL_CHARGE_OFF),
                manualChargeOffMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        return varianceDetailsList;
    }

    public int refundManualChargeOffProcess(Reconciliation reconciliation, Map<String, List<ChargeOffTransLog>> refundChargeOffMap,
                                            List<ReconciliationVarianceDetails> varianceDetailsList) {
        int refundAmount = 0;
        List<ChargeOffTransLog> refundChargeOffLogs = refundChargeOffMap.get(ChargeOffTypeEnum.REFUND.name());
        if (CollectionUtils.isNotEmpty(refundChargeOffLogs)) {
            OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
            overFlowPaymentExample.createCriteria().andBankSerialIn(refundChargeOffLogs.stream()
                    .map(ChargeOffTransLog::getBankSerial).collect(Collectors.toList()));
            Map<String, String> channelMap = overFlowPaymentMapper.selectByExample(overFlowPaymentExample).stream().collect(Collectors
                    .toMap(OverFlowPayment::getBankSerial, OverFlowPayment::getChannel));
            for (ChargeOffTransLog chargeOffTransLog : refundChargeOffLogs) {
                refundAmount += chargeOffTransLog.getAmount();
                ReconciliationVarianceDetails varianceDetails = new ReconciliationVarianceDetails();
                varianceDetails.setReconciliationNo(reconciliation.getReconciliationNo());
                varianceDetails.setBusinessDate(reconciliation.getBusinessDate());
                varianceDetails.setReconciliationType(reconciliation.getReconciliationType());
                varianceDetails.setSerialNumber(chargeOffTransLog.getBankSerial());
                varianceDetails.setDifferenceType(ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode().toString());
                varianceDetails.setDifferentAmount(chargeOffTransLog.getAmount());
                varianceDetails.setRepayChannel(getChannelName(channelMap.get(chargeOffTransLog.getBankSerial())));
                varianceDetailsList.add(varianceDetails);
            }
        }
        return refundAmount;
    }

    public void calculateReconciliationDataV2(Reconciliation reconciliation, Map<String, Integer> offlineRepayMap,
                                              Map<String, Integer> repayReverseMap, Map<String, Integer> refundsMap,
                                              Map<String, Integer> manualChargeOffMap,
                                              List<ChargeOffTransLog> chargeOffTransLogs,
                                              Map<String, Map<String, Integer>> chargeOffTransLogsMap,
                                              List<ReconciliationVarianceDetails> varianceDetailsList
                                           ) {

        int reconciliationNumber = offlineRepayMap.size() + repayReverseMap.size() + refundsMap.size() + manualChargeOffMap.size();
        Collection<Integer> values = new ArrayList<>();
        values.addAll(offlineRepayMap.values());
        values.addAll(refundsMap.values());
        values.addAll(manualChargeOffMap.values());
        //工单金额 线下还款工单金额—还款冲销工单金额+单笔退款工单金额+人工销账工单金额
        long reconciliationAmount = values.stream().mapToLong(Integer::intValue).sum() - repayReverseMap
                .values().stream().mapToLong(Integer::intValue).sum();

        //销帐工单数 线下还款工单数+还款冲销工单数+单笔退款工单数+人工销账工单数
        int reconciledNumber = chargeOffTransLogsMap.values().stream().mapToInt(Map::size).sum();
        //销帐金额 线下还款销帐记录金额 — 还款冲销销帐记录金额（为负值，取绝对值）+ 单笔退款销帐记录金额
        //= 销帐金额 线下还款销帐记录金额 + 还款冲销销帐记录金额（原值）+ 单笔退款销帐记录金额
        long reconciledAmount = chargeOffTransLogs.stream().mapToLong(c -> Optional.ofNullable(c.getAmount())
                .orElse(0)).sum();
        long differentAmount = Math.abs(reconciledAmount - reconciliationAmount);
        processReconciliationResult(reconciliation, varianceDetailsList, differentAmount, reconciliationNumber, reconciliationAmount,
                reconciledNumber, reconciledAmount);
    }

    public void queryWorkOrderDataV2(Date yesterdayDateTime, Date todayDateTime, JSONObject zhihe,
                                     List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders,
                                     List<WorkOrderRepayReverse> workOrderRepayReverses,
                                     List<Refund> refunds, Map<String, Integer> offlineRepayMap,
                                     Map<String, Integer> repayReverseMap, Map<String, Integer> refundsMap,
                                     Map<String, Integer> manualChargeOffMap) {
        //先查询前一天的线下还款工单
        List<String> statusList = Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name(),
                WorkOrderStatusEnum.EXCEPTION.name());
        OfflineRepayWorkOrderExample offlineRepayWorkOrderExample = new OfflineRepayWorkOrderExample();
        offlineRepayWorkOrderExample.createCriteria().andAuditDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andAuditDateLessThan(todayDateTime)
                .andStatusIn(statusList);
        offlineRepayWorkOrders.addAll(offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(offlineRepayWorkOrderExample));
        //查询冲销的工单
        WorkOrderRepayReverseExample workOrderRepayReverseExample = new WorkOrderRepayReverseExample();
        workOrderRepayReverseExample.createCriteria().andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode())
                .andAuditDateGreaterThanOrEqualTo(yesterdayDateTime).andAuditDateLessThan(todayDateTime)
                .andStatusIn(statusList);
        workOrderRepayReverses.addAll(workOrderRepayReverseMapper.selectByExample(workOrderRepayReverseExample));
        //查询退款工单
        RefundExample refundExample = new RefundExample();
        refundExample.createCriteria().andAuditTimeGreaterThanOrEqualTo(yesterdayDateTime).andAuditTimeLessThan(todayDateTime)
                .andRefundTypeEqualTo(RefundType.SINGLE_REFUND.name())
                .andStatusIn(Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name()));
        refunds.addAll(refundMapper.selectByExample(refundExample));
        //查询人工销账工单
        ChargeOffWorkOrderExample chargeOffWorkOrderExample = new ChargeOffWorkOrderExample();
        chargeOffWorkOrderExample.createCriteria().andChargeOffDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andChargeOffDateLessThan(todayDateTime)
                .andStatusEqualTo(WorkOrderStatusEnum.FINISHED.name());
        List<ChargeOffWorkOrder> manualChargeOffWorkOrders = chargeOffWorkOrderMapper.selectByExample(chargeOffWorkOrderExample);

        //根据工单号进行分组
        offlineRepayMap.putAll(offlineRepayWorkOrders.stream().filter(o -> checkWorkOrderIsZhiHe(zhihe, o.getTransferInformation())
        ).collect(Collectors.groupingBy(OfflineRepayWorkOrder::getWorkOrderNo,
                Collectors.summingInt(o -> Optional.ofNullable(o.getBalanceAmount()).orElse(0)))));
        for (String workOrderNo : offlineRepayMap.keySet()) {
            OfflineRepayPlanDeductStatusExample repayPlanDeductStatusExample = new OfflineRepayPlanDeductStatusExample();
            repayPlanDeductStatusExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo)
                    .andStatusEqualTo(WorkOrderStatusEnum.FINISHED.name());
            List<OfflineRepayPlanDeductStatus> offlineRepayPlanDeductStatuses = offlineRepayPlanDeductStatusMapper
                    .selectByExample(repayPlanDeductStatusExample);
            int sum = offlineRepayPlanDeductStatuses.stream().mapToInt(o -> Optional.ofNullable(o.getAmount()).orElse(0)).sum();
            offlineRepayMap.put(workOrderNo, sum);
        }

        repayReverseMap.putAll(workOrderRepayReverses.stream().filter(w -> { String stagePlanNo = w.getStagePlanNo();
            return !stagePlanNo.startsWith("JX") && !stagePlanNo.startsWith("JA");
        }).collect(Collectors.groupingBy(WorkOrderRepayReverse::getWorkOrderNo,
                Collectors.summingInt(r -> Optional.ofNullable(r.getAmount()).orElse(0)))));

        refundsMap.putAll(refunds.stream().collect(Collectors.groupingBy(Refund::getRefundNo,
                Collectors.summingInt(r -> Optional.ofNullable(r.getAmount()).orElse(0)))));

        manualChargeOffMap.putAll(manualChargeOffWorkOrders.stream().collect(Collectors.groupingBy(ChargeOffWorkOrder::getWorkNo,
                Collectors.summingInt(w -> Optional.ofNullable(w.getAmount()).orElse(0)))));
    }

    public void queryChargeOffDataV2(Date yesterdayDateTime, Date todayDateTime, JSONObject zhihe,
                                     List<ChargeOffTransLog> chargeOffTransLogs, List<ChargeOffTransLog> refundChargeOffTransLogs,
                                     Map<String, List<ChargeOffTransLog>> refundChargeOffMap,
                                     Map<String, Map<String, Integer>> chargeOffTransLogsMap) {
        //查询销帐记录
        ChargeOffTransLogExample chargeOffTransLogExample = new ChargeOffTransLogExample();
        chargeOffTransLogExample.createCriteria().andChargeOffDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andChargeOffDateLessThan(todayDateTime)
                .andChargeOffTypeIn(Arrays.asList(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name(), ChargeOffTypeEnum.REPAY_REVERSE.name(), ChargeOffTypeEnum.SYSTEM_REFUND.name()))
                .andStatusEqualTo(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        List<ChargeOffTransLog> queryChargeOffTransLogs = chargeOffTransLogMapper.selectByExample(chargeOffTransLogExample);
        //过滤智禾
        chargeOffTransLogs.addAll(queryChargeOffTransLogs.stream().filter(this::filterZhiHe).collect(Collectors.toList()));

        //查询人工销账记录
        chargeOffTransLogExample.clear();
        chargeOffTransLogExample.createCriteria().andChargeOffDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andChargeOffDateLessThan(todayDateTime).andChargeOffTypeNotIn(Arrays.asList(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name(), ChargeOffTypeEnum.REPAY_REVERSE.name(), ChargeOffTypeEnum.SYSTEM_REFUND.name()))
                .andStatusEqualTo(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        List<ChargeOffTransLog> queryManualChargeOffTransLogs = chargeOffTransLogMapper.selectByExample(chargeOffTransLogExample);
        queryManualChargeOffTransLogs.forEach(log -> log.setChargeOffType(MANUAL_CHARGE_OFF));
        //过滤智禾
        chargeOffTransLogs.addAll(queryManualChargeOffTransLogs.stream().filter(this::filterZhiHe).collect(Collectors.toList()));

        chargeOffTransLogsMap.putAll(chargeOffTransLogs.stream().collect(Collectors.groupingBy(ChargeOffTransLog
                ::getChargeOffType, Collectors.groupingBy(ChargeOffTransLog::getWorkNo, Collectors.summingInt(c -> Math
                .abs(Optional.ofNullable(c.getAmount()).orElse(0)))))));

    }

    private List<ReconciliationVarianceDetails> compareDataDifferences(Map<String, Integer> reconciledMap,
                                                                       Map<String, Integer> reconciliationMap,
                                                                       Reconciliation reconciliation, Integer s1, Integer s2) {
        Map<String, Integer> reconciliationMapCopy = new HashMap<>(reconciliationMap);
        List<ReconciliationVarianceDetails> varianceDetailsList = new ArrayList<>();
        if (reconciledMap != null) {
            reconciledMap.forEach((k, v) -> {
                Integer reconciliationAmount = reconciliationMapCopy.get(k);
                if (reconciliationAmount == null) {
                    //被对账记录多的
                    getVarianceDetails(reconciliation, varianceDetailsList, k, v, s1);
                    return;
                }
                reconciliationMapCopy.remove(k);
                int result = v - reconciliationAmount;
                if (result == 0) return;
                //两边金额有差异的
                getVarianceDetails(reconciliation, varianceDetailsList, k, Math.abs(result), result > 0 ? s1 : s2);
            });
        }
        //对账的记录多
        reconciliationMapCopy.forEach((k, v) -> getVarianceDetails(reconciliation, varianceDetailsList, k, v, s2));
        return varianceDetailsList;
    }

    private void getVarianceDetails(Reconciliation reconciliation, List<ReconciliationVarianceDetails> varianceDetailsList,
                                    String businessSerialNumber, Integer differentAmount, Integer differenceType) {
        ReconciliationVarianceDetails varianceDetails = new ReconciliationVarianceDetails();
        varianceDetails.setReconciliationNo(reconciliation.getReconciliationNo());
        varianceDetails.setReconciliationType(reconciliation.getReconciliationType());
        varianceDetails.setBusinessDate(reconciliation.getBusinessDate());
        if (ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF.name().equals(reconciliation.getReconciliationType())) {
            varianceDetails.setWorkOrderNo(businessSerialNumber);
        } else {
            varianceDetails.setSerialNumber(businessSerialNumber);
        }
        varianceDetails.setDifferenceType(differenceType.toString());
        varianceDetails.setDifferentAmount(differentAmount);
        varianceDetailsList.add(varianceDetails);
    }

    public void synchVarianceDetails(Reconciliation reconciliation, List<ReconciliationVarianceDetails> varianceDetailsList) {
        List<ReconDiffDetail> reconDiffDetails = varianceDetailsList.stream().map(v -> {
            ReconDiffDetail reconDiffDetail = new ReconDiffDetail();
            reconDiffDetail.setDiffAmount(Long.valueOf(v.getDifferentAmount()));
            reconDiffDetail.setReconDate(new Date());
            reconDiffDetail.setTransDate(DateUtil.convert2Date(v.getBusinessDate(), DateUtil.NYR));
            reconDiffDetail.setBizType("ACCOUNT_CHARGE");
            reconDiffDetail.setReconSerial(UUID.randomUUID().toString());
            reconDiffDetail.setParentReconSerial(reconciliation.getReconciliationNo());
            reconDiffDetail.setReconType(v.getReconciliationType());
            reconDiffDetail.setDiffType(v.getDifferenceType());
            reconDiffDetail.setPartner(v.getRepayChannel());
            // 设置交易流水号
            final String serialNumber = getSerialNumber(v);
            reconDiffDetail.setTradeSerial(serialNumber);
            // 获取银行流水号，并根据银行流水号填充转账日期和挂账人
            reconDiffDetail.setExtraInfo(buildExtraInfo(getBankSerial(v, serialNumber)));
            return reconDiffDetail;
        }).collect(Collectors.toList());
        reconciliationFeignClient.addReconResultDetails(reconDiffDetails);
    }

    /**
     * 获取流水号
     *
     * @param v varianceDetails
     * @return 流水号
     */
    private String getSerialNumber(ReconciliationVarianceDetails v) {
        if (ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF.name().equals(v.getReconciliationType())) {
            String workOrderNo = v.getWorkOrderNo();
            return StringUtils.isNotBlank(workOrderNo) ? workOrderNo : v.getSerialNumber();
        }
        return v.getSerialNumber();
    }

    /**
     * 获取银行流水号
     *
     * @param v             varianceDetails
     * @param serialNumber  流水号
     * @return 银行流水号
     */
    private String getBankSerial(ReconciliationVarianceDetails v, String serialNumber) {
        if (StringUtils.isBlank(serialNumber)) {
            return null;
        }
        if (!ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF.name().equals(v.getReconciliationType())) {
            return serialNumber;
        }
        //根据工单号查询销账流水
        ChargeOffTransLogExample chargeOffExample = new ChargeOffTransLogExample();
        chargeOffExample.createCriteria().andWorkNoEqualTo(serialNumber);
        List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogMapper.selectByExample(chargeOffExample);
        if (CollectionUtils.isEmpty(chargeOffTransLogs)) {
            return null;
        }
        return chargeOffTransLogs.get(0).getBankSerial();
    }

    /**
     * 构建额外信息
     *
     * @param bankSerial 银行流水号
     * @return 额外信息
     */
    private Map<String, Object> buildExtraInfo(String bankSerial) {
        Map<String, Object> extraInfo = new HashMap<>();
        if (StringUtils.isBlank(bankSerial)) {
            return extraInfo;
        }

        //查询挂账记录
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            return extraInfo;
        }

        //填充额外信息
        OverFlowPayment overFlowPayment = overFlowPayments.get(0);
        if (overFlowPayment.getTransDate() != null) {
            extraInfo.put("transferDate", overFlowPayment.getTransDate());
        }
        if (StringUtils.isNotBlank(overFlowPayment.getChargeUpId())) {
            extraInfo.put("chargeUpId", overFlowPayment.getChargeUpId());
        }
        return extraInfo;
    }

    private void synchClearReconciliationResult(Reconciliation reconciliation) {
        ClearReconDiffDetailReq clearReconDiffDetailReq = new ClearReconDiffDetailReq();
        clearReconDiffDetailReq.setParentReconSerial(reconciliation.getReconciliationNo());
        clearReconDiffDetailReq.setBizType("ACCOUNT_CHARGE");
        clearReconDiffDetailReq.setReconType(reconciliation.getReconciliationType());
        ClearReconDiffDetailResp clearReconDiffDetailResp = reconciliationFeignClient.clearReconDiffDetails(clearReconDiffDetailReq);
        if (!"SUCCESS".equals(clearReconDiffDetailResp.getStatus())) {
            throw new CjjClientException(12001, "清除远程服务的差异出现异常！！" + clearReconDiffDetailResp.getMessage());
        }
    }

    private boolean filterZhiHe(ChargeOffTransLog chargeOffTransLog) {
        //根据bankSerial查询挂帐记录
        OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
        overFlowPaymentExample.createCriteria().andBankSerialEqualTo(chargeOffTransLog.getBankSerial());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(overFlowPaymentExample);
        if (CollectionUtils.isEmpty(overFlowPayments)) return true;
        String channel = overFlowPayments.get(0).getChannel();
        return channel == null ||  !channel.contains("JX");
    }

    private boolean checkChargeIsZhiHeBySerial(String bankSerial, JSONObject zhihe) {
        if (zhihe == null) return true;
        //根据bankSerial查询挂帐记录
        OverFlowPaymentExample overFlowPaymentExample = new OverFlowPaymentExample();
        overFlowPaymentExample.createCriteria().andBankSerialEqualTo(bankSerial);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(overFlowPaymentExample);
        if (CollectionUtils.isEmpty(overFlowPayments)) return true;
        String channel = overFlowPayments.get(0).getChannel();
        return zhihe.getJSONObject(channel) == null;
    }

    private boolean checkWorkOrderIsZhiHe(JSONObject zhihe, String chargeUpInfo) {
        if (zhihe != null) {
            JSONArray objects = JSONObject.parseArray(chargeUpInfo);
            for (int i = 0; i < objects.size(); i++) {
                String channel = (String) objects.getJSONObject(i).get("channel");
                if (zhihe.getJSONObject(channel) != null) {
                    return false;
                }
            }
        }
        return true;
    }

    private String centToYuan(Integer cent) {
        return cent == null ? null :
                new BigDecimal(cent).divide(new BigDecimal(100)).setScale(2, RoundingMode.DOWN).toPlainString();
    }

    private Integer yuanToCent(String yuan) {
        if (StringUtils.isBlank(yuan)) return null;
        String newTransAmountStr = yuan.replace(",", "");
        String tempAmount = new BigDecimal(newTransAmountStr).multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
        return Integer.valueOf(tempAmount);
    }

    public String getChannelName(String bizName) {
        if (StringUtils.isNotBlank(bizName)) {
            JSONObject chargeConfigs = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
            JSONObject zhiheJsonObject = chargeConfigs.getJSONObject("ZHIHE");
            JSONObject shuheJsonObject = chargeConfigs.getJSONObject("SHUHE");
            JSONObject tempJsonObject = new JSONObject();
            tempJsonObject.putAll(zhiheJsonObject);
            tempJsonObject.putAll(shuheJsonObject);
            JSONObject jsonObject = tempJsonObject.getJSONObject(bizName);
            if (jsonObject != null) {
                return jsonObject.getString("NAME");
            }
        }
        return bizName;
    }


    @Transactional(transactionManager = "transactionManager0")
    public void chargeOffReconciliationV2(Reconciliation reconciliation) {
        //清除reconciliation服务的远程差异数据
        ClearReconDiffDetailReq clearReconDiffDetailReq = new ClearReconDiffDetailReq();
        clearReconDiffDetailReq.setParentReconSerial(reconciliation.getReconciliationNo());
        clearReconDiffDetailReq.setBizType("ACCOUNT_CHARGE");
        clearReconDiffDetailReq.setReconType(reconciliation.getReconciliationType());
        reconciliationFeignClient.clearReconDiffDetails(clearReconDiffDetailReq);
        //删除本地差异数据
        ReconciliationVarianceDetailsExample varianceDetailsExample = new ReconciliationVarianceDetailsExample();
        varianceDetailsExample.createCriteria().andReconciliationNoEqualTo(reconciliation.getReconciliationNo());
        varianceDetailsMapper.deleteByExample(varianceDetailsExample);

        JSONObject zhihe = new JSONObject();
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        zhihe.putAll(jsonObject.getJSONObject("ZHIHE"));
        Date todayDateTime = DateUtil.convert2Date(reconciliation.getBusinessDate(), DateUtil.NYR);
        Date tomorrowDateTime = Date.from(LocalDate.parse(reconciliation.getBusinessDate(), DateTimeFormatter.ofPattern(DateUtil.NYR))
                .plusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders = new ArrayList<>();
        List<WorkOrderRepayReverse> workOrderRepayReverses = new ArrayList<>();
        List<Refund> refunds = new ArrayList<>();
        Map<String, Integer> offlineRepayMap = new HashMap<>();
        Map<String, Integer> repayReverseMap = new HashMap<>();
        Map<String, Integer> refundsMap = new HashMap<>();
        Map<String, Integer> manualChargeOffMap = new HashMap<>();
        queryWorkOrderDataV2(todayDateTime, tomorrowDateTime, zhihe, offlineRepayWorkOrders, workOrderRepayReverses, refunds,
                offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap);
        List<ChargeOffTransLog> chargeOffTransLogs = new ArrayList<>();
        List<ChargeOffTransLog> refundChargeOffTransLogs = new ArrayList<>();
        Map<String, List<ChargeOffTransLog>> refundChargeOffMap = new HashMap<>();
        Map<String, Map<String, Integer>> chargeOffTransLogsMap = new HashMap<>();
        queryChargeOffDataV2(todayDateTime, tomorrowDateTime, zhihe, chargeOffTransLogs, refundChargeOffTransLogs, refundChargeOffMap,
                chargeOffTransLogsMap);
        List<ReconciliationVarianceDetails> varianceDetailsList = chargeOffReconciliationProcessV2(reconciliation,
                offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap, chargeOffTransLogsMap);
        //计算对账数据
        calculateReconciliationDataV2(reconciliation, offlineRepayMap, repayReverseMap, refundsMap, manualChargeOffMap, chargeOffTransLogs,
                chargeOffTransLogsMap, varianceDetailsList);
        //更新对账记录
        reconciliationMapper.updateByPrimaryKeySelective(reconciliation);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void chargeOffReconciliation(Reconciliation reconciliation) {
        //清除reconciliation服务的远程差异数据
        ClearReconDiffDetailReq clearReconDiffDetailReq = new ClearReconDiffDetailReq();
        clearReconDiffDetailReq.setParentReconSerial(reconciliation.getReconciliationNo());
        clearReconDiffDetailReq.setBizType("ACCOUNT_CHARGE");
        clearReconDiffDetailReq.setReconType(reconciliation.getReconciliationType());
        reconciliationFeignClient.clearReconDiffDetails(clearReconDiffDetailReq);
        //删除本地差异数据
        ReconciliationVarianceDetailsExample varianceDetailsExample = new ReconciliationVarianceDetailsExample();
        varianceDetailsExample.createCriteria().andReconciliationNoEqualTo(reconciliation.getReconciliationNo());
        varianceDetailsMapper.deleteByExample(varianceDetailsExample);

        JSONObject zhihe = new JSONObject();
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        zhihe.putAll(jsonObject.getJSONObject("ZHIHE"));
        Date todayDateTime = DateUtil.convert2Date(reconciliation.getBusinessDate(), DateUtil.NYR);
        Date tomorrowDateTime = Date.from(LocalDate.parse(reconciliation.getBusinessDate(),DateTimeFormatter.ofPattern(DateUtil.NYR))
                .plusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders = new ArrayList<>();
        List<WorkOrderRepayReverse> workOrderRepayReverses = new ArrayList<>();
        List<Refund> refunds = new ArrayList<>();
        Map<String, Integer> offlineRepayMap = new HashMap<>();
        Map<String, Integer> repayReverseMap = new HashMap<>();
        Map<String, Integer> refundsMap = new HashMap<>();
        queryWorkOrderData(todayDateTime, tomorrowDateTime, zhihe, offlineRepayWorkOrders, workOrderRepayReverses, refunds,
                offlineRepayMap, repayReverseMap, refundsMap);
        List<ChargeOffTransLog> chargeOffTransLogs = new ArrayList<>();
        List<ChargeOffTransLog> refundChargeOffTransLogs = new ArrayList<>();
        Map<String, List<ChargeOffTransLog>> refundChargeOffMap = new HashMap<>();
        Map<String, Map<String, Integer>> chargeOffTransLogsMap = new HashMap<>();
        queryChargeOffData(todayDateTime, tomorrowDateTime, zhihe, chargeOffTransLogs, refundChargeOffTransLogs, refundChargeOffMap,
                chargeOffTransLogsMap);
        List<ReconciliationVarianceDetails> varianceDetailsList = chargeOffReconciliationProcess(reconciliation,
                offlineRepayMap, repayReverseMap, refundsMap, chargeOffTransLogsMap);
        //退款人工销帐的处理
        int refundAmount = refundManualChargeOffProcess(reconciliation, refundChargeOffMap, varianceDetailsList);
        //计算对账数据
        calculateReconciliationData(reconciliation, offlineRepayMap, repayReverseMap, refundsMap, chargeOffTransLogs,
                refundChargeOffMap, chargeOffTransLogsMap, varianceDetailsList, refundAmount);
        //更新对账记录
        reconciliationMapper.updateByPrimaryKeySelective(reconciliation);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void chargeOffReconciliation() {
        JSONObject zhihe = new JSONObject();
        Reconciliation reconciliation = checkAndGetReconciliation(zhihe, ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF);
        if (reconciliation == null) return;
        //清除远程的对账差异
        synchClearReconciliationResult(reconciliation);
        Date yesterdayDateTime = Date.from(LocalDate.now().minusDays(1L).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        Date todayDateTime = Date.from(LocalDate.now().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders = new ArrayList<>();
        List<WorkOrderRepayReverse> workOrderRepayReverses = new ArrayList<>();
        List<Refund> refunds = new ArrayList<>();
        Map<String, Integer> offlineRepayMap = new HashMap<>();
        Map<String, Integer> repayReverseMap = new HashMap<>();
        Map<String, Integer> refundsMap = new HashMap<>();
        queryWorkOrderData(yesterdayDateTime, todayDateTime, zhihe, offlineRepayWorkOrders, workOrderRepayReverses, refunds,
                offlineRepayMap, repayReverseMap, refundsMap);
        List<ChargeOffTransLog> chargeOffTransLogs = new ArrayList<>();
        List<ChargeOffTransLog> refundChargeOffTransLogs = new ArrayList<>();
        Map<String, List<ChargeOffTransLog>> refundChargeOffMap = new HashMap<>();
        Map<String, Map<String, Integer>> chargeOffTransLogsMap = new HashMap<>();
        queryChargeOffData(yesterdayDateTime, todayDateTime, zhihe, chargeOffTransLogs, refundChargeOffTransLogs, refundChargeOffMap,
                chargeOffTransLogsMap);
        List<ReconciliationVarianceDetails> varianceDetailsList = chargeOffReconciliationProcess(reconciliation,
                offlineRepayMap, repayReverseMap, refundsMap, chargeOffTransLogsMap);
        //退款人工销帐的处理
        int refundAmount = refundManualChargeOffProcess(reconciliation, refundChargeOffMap, varianceDetailsList);
        //计算对账数据
        calculateReconciliationData(reconciliation, offlineRepayMap, repayReverseMap, refundsMap, chargeOffTransLogs,
                refundChargeOffMap, chargeOffTransLogsMap, varianceDetailsList, refundAmount);
        reconciliationMapper.insertSelective(reconciliation);
    }

    public void queryWorkOrderData(Date yesterdayDateTime,Date todayDateTime,JSONObject zhihe ,
                                   List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders,
                                   List<WorkOrderRepayReverse> workOrderRepayReverses,
                                   List<Refund> refunds, Map<String, Integer> offlineRepayMap,
                                   Map<String, Integer> repayReverseMap,Map<String, Integer> refundsMap) {
        //先查询前一天的线下还款工单
        List<String> statusList = Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name(),
                WorkOrderStatusEnum.EXCEPTION.name());
        OfflineRepayWorkOrderExample offlineRepayWorkOrderExample = new OfflineRepayWorkOrderExample();
        offlineRepayWorkOrderExample.createCriteria().andAuditDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andAuditDateLessThan(todayDateTime)
                .andStatusIn(statusList);
        offlineRepayWorkOrders.addAll(offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(offlineRepayWorkOrderExample));
        //查询冲销的工单
        WorkOrderRepayReverseExample workOrderRepayReverseExample = new WorkOrderRepayReverseExample();
        workOrderRepayReverseExample.createCriteria().andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode())
                .andAuditDateGreaterThanOrEqualTo(yesterdayDateTime).andAuditDateLessThan(todayDateTime)
                .andStatusIn(statusList);
        workOrderRepayReverses.addAll(workOrderRepayReverseMapper.selectByExample(workOrderRepayReverseExample));
        //查询退款工单
        RefundExample refundExample = new RefundExample();
        refundExample.createCriteria().andAuditTimeGreaterThanOrEqualTo(yesterdayDateTime).andAuditTimeLessThan(todayDateTime)
                .andRefundTypeEqualTo(RefundType.SINGLE_REFUND.name())
                .andStatusIn(Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.SUCCESS.name()));
        refunds.addAll(refundMapper.selectByExample(refundExample));

        //根据工单号进行分组
        offlineRepayMap.putAll(offlineRepayWorkOrders.stream().filter(o -> checkWorkOrderIsZhiHe(zhihe, o.getTransferInformation())
        ).collect(Collectors.groupingBy(OfflineRepayWorkOrder::getWorkOrderNo,
                Collectors.summingInt(o -> Optional.ofNullable(o.getBalanceAmount()).orElse(0)))));
        for (String workOrderNo : offlineRepayMap.keySet()) {
            OfflineRepayPlanDeductStatusExample repayPlanDeductStatusExample = new OfflineRepayPlanDeductStatusExample();
            repayPlanDeductStatusExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo)
                    .andStatusEqualTo(WorkOrderStatusEnum.FINISHED.name());
            List<OfflineRepayPlanDeductStatus> offlineRepayPlanDeductStatuses = offlineRepayPlanDeductStatusMapper
                    .selectByExample(repayPlanDeductStatusExample);
            int sum = offlineRepayPlanDeductStatuses.stream().mapToInt(o -> Optional.ofNullable(o.getAmount()).orElse(0)).sum();
            offlineRepayMap.put(workOrderNo, sum);
        }

        repayReverseMap.putAll(workOrderRepayReverses.stream().filter(w -> { String stagePlanNo = w.getStagePlanNo();
            return !stagePlanNo.startsWith("JX") && !stagePlanNo.startsWith("JA");
        }).collect(Collectors.groupingBy(WorkOrderRepayReverse::getWorkOrderNo,
                Collectors.summingInt(r -> Optional.ofNullable(r.getAmount()).orElse(0)))));

        refundsMap.putAll(refunds.stream().collect(Collectors.groupingBy(Refund::getRefundNo,
                Collectors.summingInt(r -> Optional.ofNullable(r.getAmount()).orElse(0)))));
    }

    public void queryChargeOffData(Date yesterdayDateTime,Date todayDateTime,JSONObject zhihe,
                                   List<ChargeOffTransLog> chargeOffTransLogs, List<ChargeOffTransLog> refundChargeOffTransLogs,
                                   Map<String, List<ChargeOffTransLog>> refundChargeOffMap,
                                   Map<String, Map<String, Integer>> chargeOffTransLogsMap) {
        //查询销帐记录
        ChargeOffTransLogExample chargeOffTransLogExample = new ChargeOffTransLogExample();
        chargeOffTransLogExample.createCriteria().andChargeOffDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andChargeOffDateLessThan(todayDateTime)
                .andChargeOffTypeIn(Arrays.asList(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name(), ChargeOffTypeEnum.REPAY_REVERSE.name()))
                .andStatusEqualTo(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        List<ChargeOffTransLog> queryChargeOffTransLogs =chargeOffTransLogMapper.selectByExample(chargeOffTransLogExample);
        chargeOffTransLogExample.clear();
        chargeOffTransLogExample.createCriteria().andChargeOffDateGreaterThanOrEqualTo(yesterdayDateTime)
                .andChargeOffDateLessThan(todayDateTime).andChargeOffTypeLike("%REFUND%")
                .andStatusEqualTo(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        List<ChargeOffTransLog> queryRefundChargeOffTransLogs =chargeOffTransLogMapper.selectByExample(chargeOffTransLogExample);

        //对销帐的线下还款、还款冲销、退款进行处理
        chargeOffTransLogs.addAll(queryChargeOffTransLogs.stream().filter(c -> checkChargeIsZhiHeBySerial(c.getBankSerial(),
                zhihe)).collect(Collectors.toList()));

        refundChargeOffTransLogs.addAll(queryRefundChargeOffTransLogs.stream().filter(r -> checkChargeIsZhiHeBySerial(r
                .getBankSerial(), zhihe)).collect(Collectors.toList()));

        refundChargeOffMap.putAll(refundChargeOffTransLogs.stream().collect(Collectors.groupingBy(ChargeOffTransLog::getChargeOffType)));
        List<ChargeOffTransLog> systemRefundChargeOffMap=refundChargeOffMap.get(ChargeOffTypeEnum.SYSTEM_REFUND.name());
        if (CollectionUtils.isNotEmpty(systemRefundChargeOffMap)) {
            chargeOffTransLogs.addAll(systemRefundChargeOffMap);
        }
        chargeOffTransLogsMap.putAll(chargeOffTransLogs.stream().collect(Collectors.groupingBy(ChargeOffTransLog
                ::getChargeOffType, Collectors.groupingBy(ChargeOffTransLog::getWorkNo, Collectors.summingInt(c -> Math
                .abs(Optional.ofNullable(c.getAmount()).orElse(0)))))));

    }

    public List<ReconciliationVarianceDetails> chargeOffReconciliationProcess(Reconciliation reconciliation,
                                                                              Map<String, Integer> offlineRepayMap,
                                                                              Map<String, Integer> repayReverseMap,
                                                                              Map<String, Integer> refundsMap,
                                                                              Map<String, Map<String, Integer>> chargeOffTransLogsMap) {
        List<ReconciliationVarianceDetails> varianceDetailsList = new ArrayList<>();
        //线下还款和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name())
                , offlineRepayMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        //还款冲销和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.REPAY_REVERSE.name()),
                repayReverseMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        //系统退款和销帐对账
        varianceDetailsList.addAll(compareDataDifferences(chargeOffTransLogsMap.get(ChargeOffTypeEnum.SYSTEM_REFUND.name()),
                refundsMap, reconciliation, ReconciliationDifferencesTypesEnum.CHARGE_OFF_MORE_WORK_ORDER_LESS.getCode(),
                ReconciliationDifferencesTypesEnum.WORK_ORDER_MORE_CHARGE_OFF_LESS.getCode()));
        return varianceDetailsList;
    }

    public void calculateReconciliationData(Reconciliation reconciliation, Map<String, Integer> offlineRepayMap,
                                            Map<String, Integer> repayReverseMap, Map<String, Integer> refundsMap,
                                            List<ChargeOffTransLog> chargeOffTransLogs,
                                            Map<String, List<ChargeOffTransLog>> refundChargeOffMap,
                                            Map<String, Map<String, Integer>> chargeOffTransLogsMap,
                                            List<ReconciliationVarianceDetails> varianceDetailsList, long refundAmount) {

        int reconciliationNumber = offlineRepayMap.size() + repayReverseMap.size() + refundsMap.size();
        Collection<Integer> values = new ArrayList<>();
        values.addAll(offlineRepayMap.values());
        values.addAll(refundsMap.values());
        //工单金额 线下还款工单金额—还款冲销工单金额+单笔退款工单金额
        long reconciliationAmount = values.stream().mapToLong(Integer::intValue).sum() - repayReverseMap
                .values().stream().mapToLong(Integer::intValue).sum();
        List<ChargeOffTransLog> refundChargeOff = refundChargeOffMap.get(ChargeOffTypeEnum.REFUND.name());
        int reconciledNumber = chargeOffTransLogsMap.values().stream().mapToInt(Map::size).sum() + (refundChargeOff == null ? 0 :
                refundChargeOff.size());
        //销帐金额 线下还款销帐记录金额 — 还款冲销销帐记录金额（为负值，取绝对值）+ 单笔退款销帐记录金额
        //= 销帐金额 线下还款销帐记录金额 + 还款冲销销帐记录金额（原值）+ 单笔退款销帐记录金额
        long reconciledAmount = chargeOffTransLogs.stream().mapToLong(c -> Optional.ofNullable(c.getAmount())
                .orElse(0)).sum() + refundAmount;
        long differentAmount = Math.abs(reconciledAmount - reconciliationAmount);
        processReconciliationResult(reconciliation, varianceDetailsList, differentAmount, reconciliationNumber, reconciliationAmount,
                reconciledNumber, reconciledAmount);
    }
}