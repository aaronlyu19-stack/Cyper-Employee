package cn.caijiajia.payment.mgr.service.account.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.bo.mgr.operationlog.OperationLogDo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.PaymentSwitchConfig;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.RespCodeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ConverRuleEnum;
import cn.caijiajia.payment.common.enums.mgr.account.TransInfoImportRuleTemplateEnum;
import cn.caijiajia.payment.common.req.paymgr.account.*;
import cn.caijiajia.payment.common.resp.base.ResponseData;
import cn.caijiajia.payment.common.resp.paymgr.account.*;
import cn.caijiajia.payment.domain.dto.BPMDiyDTO;
import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoFile2DoConvertRule;
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoParseRuleConfigFileBo;
import cn.caijiajia.payment.mgr.service.account.IAccountTransInfoMgrService;
import cn.caijiajia.payment.mgr.service.account.parsefile.listener.AccountInfoListener;
import cn.caijiajia.payment.mgr.service.account.parsefile.listener.AccountTransInfoListener;
import cn.caijiajia.payment.mgr.service.account.parsefile.listener.CheckAccountTransInfoListener;
import cn.caijiajia.payment.mgr.util.ResponseUtil;
import cn.caijiajia.payment.repository.dto.converter.AccountTransInfoImportRuleConfigConverter;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoImportRuleConfigRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IUnifyOperationLogRepository;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.trade.common.bpm.bo.BizInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.BPMConstant.*;

/**
 * 账户交易明细管理服务
 */
@Service
@Slf4j
public class AccountTransInfoMgrServiceImpl implements IAccountTransInfoMgrService {

    /**
     * 账户交易相关文件 oss 目录
     */
    private static final String ACCOUNT_TRANS_INFO_FILE_URL = "payment/account-trans-info/";

    @Autowired
    @Value("${payment.oss.bucketname}")
    private String paymentBucketName;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private IAccountTransInfoImportRuleConfigRepository accountTransInfoImportRuleConfigRepository;

    @Autowired
    private IAccountInfoRepository accountInfoRepository;

    @Autowired
    private IAccountTransInfoRepository accountTransInfoRepository;

    @Autowired
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;

    @Autowired
    private AccountTransInfoImportRuleConfigConverter accountTransInfoImportRuleConfigConverter;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentSwitchConfig paymentSwitchConfig;

    @Autowired
    private BPMService bpmService;

    @Autowired
    private BpmRepository bpmRepository;

    @Autowired
    private IUnifyOperationLogRepository unifyOperationLogRepository;


    /**
     * 上传账户交易明细文件
     *
     * @param file 待上传文件对象
     * @return 返回上传后的文件位置
     */
    @Override
    public ResponseData<AccountTransUploadFileResp> uploadAccountTransFile(MultipartFile file) {
        // 文件唯一编号
        String fileNo = UUID.randomUUID().toString();
        // 文件名称
        String fileName = file.getOriginalFilename();
        // 文件路径
        String folderName = ACCOUNT_TRANS_INFO_FILE_URL + LocalDate.now();

        // 文件访问链接
        String fileVisitUrl = null;
        try {
            fileVisitUrl = s3Service.uploadFileWithReturnAddress(this.paymentBucketName, folderName, fileNo, file.getInputStream(), file.getContentType());
        } catch (IOException e) {
            log.info("Upload file error fileName={}", fileName, e);
        }
        if (StringUtils.isEmpty(fileVisitUrl)) {
            // 文件上传失败
            return ResponseUtil.fail(RespCodeEnum.ERR_UPLOAD_FILE);
        }

        // 文件上传成功，返回文件服务器上文件地址信息
        return ResponseUtil.success(
                AccountTransUploadFileResp.builder()
                        .fileNo(fileNo)
                        .folderPath(folderName)
                        .fileName(fileName)
                        .bucketName(this.paymentBucketName)
                        .build()
                , AccountTransUploadFileResp.class);
    }

    /**
     * 保存文件解析规则
     *
     * @param accountTransParseRuleFileUploadReq 待上传文件对象
     * @return 文件解析结果
     */
    @Override
    public ResponseData<AccountTransParseRuleFileUploadResp> saveTransInfoParseRuleByFile(AccountTransParseRuleFileUploadReq accountTransParseRuleFileUploadReq) {
        // 桶名
        String bucketName = accountTransParseRuleFileUploadReq.getBucketName();
        // 文件路径
        String folderPath = accountTransParseRuleFileUploadReq.getFolderPath();
        // 文件名称
        String fileNo = accountTransParseRuleFileUploadReq.getFileNo();

        // 1.检查规则文件，是否存在
        if (!s3Service.doesObjectExist(bucketName, folderPath, fileNo)) {
            // 文件不存在
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_NOT_EXISTS);
        }

        // 2.检查规则文件内容是否符合要求
        InputStream inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        ResponseData<AccountTransParseRuleFileUploadResp> importRuleFileContentError = checkImportRuleFileContent(inputStream);
        if (!Objects.isNull(importRuleFileContentError)) {
            // 文件内容不符合要求
            return importRuleFileContentError;
        }

        // 3.解析规则文件
        inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = parseImportRuleFile(inputStream, accountTransParseRuleFileUploadReq.getCreatedBy());
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            // 空文件
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_CONTENT_IS_EMPTY_ERROR);
        }

        // 4.检查是否存在审批中的规则信息
        accountTransInfoImportRuleConfigDoList = filterApprovingConfig(accountTransInfoImportRuleConfigDoList);
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            // 存在审批中的规则信息
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_EXIST_PROCESSING_BPM_ERROR);
        }

        // 5.保存导入规则信息
        saveOrUpdateAccountTransInfoImportRuleConfig(accountTransInfoImportRuleConfigDoList, accountTransParseRuleFileUploadReq.getCreatedBy());
        return ResponseUtil.success();
    }

    /**
     * 编辑交易明细文件解析规则
     *
     * @param updateAccountTransParseRuleReq 交易明细解析规则文件
     * @return
     */
    @Override
    public ResponseData<UpdateAccountTransParseRuleResp> updateTransInfoParseRule(UpdateAccountTransParseRuleReq updateAccountTransParseRuleReq) {

        List<AccountTransParseRuleReq> updateAccountTransParseRuleReqDataList = updateAccountTransParseRuleReq.getData();
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = updateAccountTransParseRuleReqDataList.stream()
                .map(updateAccountTransParseRuleReqData -> accountTransInfoImportRuleConfigConverter.mappingAccountTransParseRuleReq2AccountTransInfoImportRuleConfigDo(updateAccountTransParseRuleReqData))
                .collect(Collectors.toList());
        if (!paymentSwitchConfig.getAccountTransImportRuleBpmSwitch()) {
            // 不需要审批
            int updateIndex = accountTransInfoImportRuleConfigRepository.batchUpdateByRuleTypeBankCodeKeySelective(accountTransInfoImportRuleConfigDoList);
            if (updateIndex <= 0) {
                return ResponseUtil.fail(RespCodeEnum.ERR_UPDATE_FAIL);
            }
            return ResponseUtil.success();
        }

        submitUpdateProcess(updateAccountTransParseRuleReq.getUpdatedBy(), accountTransInfoImportRuleConfigDoList);
        return ResponseUtil.success();
    }

    /**
     * 查询交易明细文件解析规则
     *
     * @param queryAccountTransParseRuleReq
     * @return
     */
    @Override
    public ResponseData<QueryAccountTransParseRuleResp> queryAccountTransParseRule(QueryAccountTransParseRuleReq queryAccountTransParseRuleReq) {

        PageInfo<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoPageInfo = accountTransInfoImportRuleConfigRepository.listByBankCodeOrRuleIdStatus(queryAccountTransParseRuleReq.getRuleTypeEnum(), queryAccountTransParseRuleReq.getBankCodeList(), queryAccountTransParseRuleReq.getRuleIdList(), queryAccountTransParseRuleReq.getStatusEnum(), queryAccountTransParseRuleReq.getPageNo(), queryAccountTransParseRuleReq.getPageSize());
        if (accountTransInfoImportRuleConfigDoPageInfo == null) {
            return ResponseUtil.fail(RespCodeEnum.ERR_IMPORT_RULE_DB_DATA_NOT_ENABLE);
        }

        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = accountTransInfoImportRuleConfigDoPageInfo.getList();
        long total = accountTransInfoImportRuleConfigDoPageInfo.getTotal();

        QueryAccountTransParseRuleResp queryAccountTransParseRuleResp = QueryAccountTransParseRuleResp.builder()
                .total(total)
                .data(accountTransInfoImportRuleConfigDoList)
                .build();
        return ResponseUtil.success(queryAccountTransParseRuleResp);
    }

    /**
     * 查询支持银行流水标准化转换银行信息
     *
     * @param queryAccountTransParseRuleBankInfoReq
     * @return
     */
    @Override
    public ResponseData<QueryAccountTransParseRuleBankInfoResp> queryAccountTransParseBankInfoRule(QueryAccountTransParseRuleBankInfoReq queryAccountTransParseRuleBankInfoReq) {
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDos = accountTransInfoImportRuleConfigRepository.listAllBankInfo(queryAccountTransParseRuleBankInfoReq.getRuleTypeEnum(), queryAccountTransParseRuleBankInfoReq.getStatusEnum());

        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDos)) {
            return ResponseUtil.success();
        }

        List<AccountTransParseRuleBankInfoResp> accountTransParseRuleBankInfoRespList = accountTransInfoImportRuleConfigDos.stream()
                .map(accountTransInfoImportRuleConfigDo -> AccountTransParseRuleBankInfoResp.builder()
                        .bankCode(accountTransInfoImportRuleConfigDo.getBankCode())
                        .bankName(accountTransInfoImportRuleConfigDo.getBankName())
                        .build())
                .collect(Collectors.toList());
        QueryAccountTransParseRuleBankInfoResp queryAccountTransParseRuleBankInfoResp = QueryAccountTransParseRuleBankInfoResp.builder()
                .data(accountTransParseRuleBankInfoRespList)
                .build();
        return ResponseUtil.success(queryAccountTransParseRuleBankInfoResp);
    }

    /**
     * 查询导入规则对应的银行信息
     *
     * @param queryAccountBankCardInfoReq
     * @return
     */
    @Override
    public ResponseData<List<QueryAccountBankCardInfoResp>> queryAccountBankCardInfo(QueryAccountBankCardInfoReq queryAccountBankCardInfoReq) {
        List<AccountInfoDo> accountInfoDoList = accountInfoRepository.listByAccountBankType(queryAccountBankCardInfoReq.getAccountTypeV2Enum(), Arrays.asList(queryAccountBankCardInfoReq.getBankCode()), null);

        if (CollectionUtils.isEmpty(accountInfoDoList)) {
            return ResponseUtil.success();
        }

        List<QueryAccountBankCardInfoResp> queryAccountBankCardInfoResps = accountInfoDoList.stream().map(item ->
                        QueryAccountBankCardInfoResp.builder()
                                .bankCardNo(item.getAccountNo())
                                .bankCode(item.getBankType())
                                .bankName(item.getBankTypeName())
                                .build())
                .collect(Collectors.toList());
        return ResponseUtil.success(queryAccountBankCardInfoResps);
    }

    /**
     * 保存账户信息，交易明细，账户余额信息
     * 1.数据文件基本信息检查
     * 2.导入规则检查
     * 3.根据 数据文件及模板文件构建解析规则对象
     * 4.检查文件内容是否
     * 5.保存账户信息
     * 6.保存交易明细信息
     * 7.保存余额信息
     *
     * @param accountTransFileUploadReq 交易明细解析规则文件
     * @return
     */
    @Override
    public ResponseData<AccountTransFileUploadResp> saveTransInfoByFile(AccountTransFileUploadReq accountTransFileUploadReq) {
        // 桶名
        String bucketName = accountTransFileUploadReq.getBucketName();
        // 文件路径
        String folderPath = accountTransFileUploadReq.getFolderPath();
        // 文件名称
        String fileNo = accountTransFileUploadReq.getFileNo();

        // 1.数据文件基本信息检查
        ResponseData<AccountTransFileUploadResp> dataFileBasicInfoCheckResult = checkDataFileBasicInfo(bucketName, folderPath, fileNo);
        if (!Objects.isNull(dataFileBasicInfoCheckResult)) {
            // 数据文件异常
            return dataFileBasicInfoCheckResult;
        }

        // 2.导入规则检查
        AccountTransInfoImportRuleTypeEnum ruleTypeEnum = accountTransFileUploadReq.getRuleTypeEnum();
        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoImportRuleConfigRepository.getUkRuleTypeBankCode(ruleTypeEnum, accountTransFileUploadReq.getBankCode(), null);
        ResponseData<AccountTransFileUploadResp> importRuleCheckResult = checkImportRuleInfo(accountTransInfoImportRuleConfigDo);
        if (!Objects.isNull(importRuleCheckResult)) {
            // 导入规则信息异常
            return importRuleCheckResult;
        }

        long startTime = System.currentTimeMillis();
        // 3.根据 数据文件及模板文件构建解析规则对象
        InputStream inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule = buildAccountTransInfoFile2DoConvertRule(inputStream, accountTransFileUploadReq.getFileName(), accountTransInfoImportRuleConfigDo);
        if (MapUtils.isEmpty(accountTransInfoFile2DoConvertRule.getFileHeadIdxMapping()) || accountTransInfoFile2DoConvertRule.getHeaderRowNum() == null) {
            // 模板和数据文件映射关系及文件头匹配异常
            return ResponseUtil.fail(RespCodeEnum.ERR_IMPORT_RULE_FILE_HEAD_NOT_MATCH);
        }
        long ruleEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime build parse rule={}", ruleEndTime - startTime);

        // 4.检查文件内容是否正确
        long contentCheckStartTime = System.currentTimeMillis();
        inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        ResponseData<AccountTransFileUploadResp> dataContentCheckResult = checkAccountTransInfoFileContent(inputStream, accountTransInfoFile2DoConvertRule);
        if (!Objects.isNull(dataContentCheckResult)) {
            // 文件内容异常
            return dataContentCheckResult;
        }
        long contentCheckEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime check={}", contentCheckEndTime - contentCheckStartTime);

        // 5.保存账户信息
        long accountTransStartTime = System.currentTimeMillis();
        inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        Integer headerRowNum = accountTransInfoFile2DoConvertRule.getHeaderRowNum();
        Map<String, Set<String>> accountIdTransDateListMap = Maps.newHashMap();
        EasyExcel.read(inputStream, new AccountInfoListener(accountInfoRepository, sequenceClient, accountTransInfoFile2DoConvertRule, accountIdTransDateListMap, paymentConfigs)).sheet().headRowNumber(headerRowNum).doRead();
        long accountTransEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime save account info={}", accountTransEndTime - accountTransStartTime);

        // 6.保存交易明细信息
        long transInfoStartTime = System.currentTimeMillis();
        inputStream = s3Service.downloadFile(bucketName, folderPath, fileNo);
        EasyExcel.read(inputStream, new AccountTransInfoListener(accountTransInfoRepository, accountInfoRepository, accountTransInfoFile2DoConvertRule, paymentConfigs)).sheet().headRowNumber(headerRowNum).doRead();
        long transInfoEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime save trans info={}", transInfoEndTime - transInfoStartTime);

        // 7.保存余额信息
        long balanceStartTime = System.currentTimeMillis();
        saveAccountBalanceInfo(accountIdTransDateListMap);
        long balanceEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime save account balance={}", balanceEndTime - balanceStartTime);
        log.info("saveTransInfoByFile intervalTime={}", balanceEndTime - startTime);
        return ResponseUtil.success();
    }

    /**
     * 查询交易流水信息
     *
     * @param queryAccountTransInfoReq
     * @return
     */
    @Override
    public ResponseData<QueryAccountTransInfoResp> queryTransInfo(QueryAccountTransInfoReq queryAccountTransInfoReq) {

        // 账号信息
        List<AccountInfoDo> accountInfoDoList = accountInfoRepository.listByAccountBankType(AccountTypeV2Enum.BANK, queryAccountTransInfoReq.getBankCodeList(), queryAccountTransInfoReq.getBankCardNo());
        if (CollectionUtils.isEmpty(accountInfoDoList)) {
            // 银行账号错误
            QueryAccountTransInfoResp queryAccountTransInfoResp = QueryAccountTransInfoResp.builder()
                    // 总条数
                    .total(0)
                    // 账号交易信息
                    .data(Lists.newArrayList())
                    .build();
            return ResponseUtil.success(queryAccountTransInfoResp);
        }
        Map<String, AccountInfoDo> accountIdInfoMap = accountInfoDoList.stream()
                .collect(Collectors.toMap(AccountInfoDo::getAccountId, accountInfoDo -> accountInfoDo));

        // 账号对应交易流水信息
        PageInfo<AccountTransInfoDo> accountTransInfoDoPageInfo = accountTransInfoRepository.listByAccountIdsStartEndDate(new ArrayList<>(accountIdInfoMap.keySet()), queryAccountTransInfoReq.getStartAt(), queryAccountTransInfoReq.getEndAt(), queryAccountTransInfoReq.getPageNo(), queryAccountTransInfoReq.getPageSize(), "bank_transaction_date desc, id ", "desc", queryAccountTransInfoReq.getAccountTransInfoImportDataSourceEnum());

        QueryAccountTransInfoResp queryAccountTransInfoResp = QueryAccountTransInfoResp.builder()
                // 总条数
                .total(accountTransInfoDoPageInfo.getTotal())
                // 账号交易信息
                .data(buildAccountTransInfoResp(accountTransInfoDoPageInfo, accountIdInfoMap))
                .build();
        return ResponseUtil.success(queryAccountTransInfoResp);
    }

    /**
     * 删除导入规则
     *
     * @param deleteAccountTransInfoReq
     * @return
     */
    @Override
    public ResponseData<DeleteAccountTransResp> deleteTransInfo(DeleteAccountTransInfoReq deleteAccountTransInfoReq) {
        List<AccountInfoDo> accountInfoDoList = accountInfoRepository.listByAccountBankType(AccountTypeV2Enum.BANK, Arrays.asList(deleteAccountTransInfoReq.getBankCode()), deleteAccountTransInfoReq.getBankCardNo());
        if (CollectionUtils.isEmpty(accountInfoDoList)) {
            return ResponseUtil.fail(RespCodeEnum.ERR_ACCOUNT_ID_INFO_NOT_EXIST);
        }

        ArrayList<String> accountIdList = CollectionUtils.collect(accountInfoDoList, AccountInfoDo::getAccountId, new ArrayList<>());
        Date endAt = deleteAccountTransInfoReq.getEndAt();
        String endAtStr = DateUtil.dateToString(endAt, null);
        Date endTime = DateUtil.stringToDate(endAtStr + " 23:59:59", DateUtil.ALL);
        Date startAt = deleteAccountTransInfoReq.getStartAt();
        int deleteCount = accountTransInfoRepository.deleteByAccountIdsStartEndDate(accountIdList, startAt, endTime, AccountTransInfoImportDataSourceEnum.OFF_LINE);
        DeleteAccountTransResp deleteAccountTransResp = DeleteAccountTransResp.builder()
                .total(deleteCount)
                .build();

        if (deleteCount > 0) {
            // 删除对应当日余额信息
            DateTimeFormatter dateTimeFormatterYMD = DateTimeFormatter.ofPattern(DateUtil.DATA_FORMAT_Y_M_D);
            String startYMD = DateFormatUtils.format(startAt, DateUtil.DATA_FORMAT_Y_M_D);
            LocalDate startLocalDate = LocalDate.parse(startYMD, dateTimeFormatterYMD);

            String endYMD = DateFormatUtils.format(endAt, DateUtil.DATA_FORMAT_Y_M_D);
            LocalDate endLocalDate = LocalDate.parse(endYMD, dateTimeFormatterYMD);

            while (startLocalDate.isBefore(endLocalDate)
                    || startLocalDate.isEqual(endLocalDate)) {
                String accountId = accountIdList.get(0);

                ZonedDateTime zonedDateTime = startLocalDate.atStartOfDay(ZoneId.systemDefault());
                accountBalanceInfoRepository.deleteByAccountIdBankTransactionDate(accountId, Date.from(zonedDateTime.toInstant()));
                startLocalDate = startLocalDate.plusDays(1);
            }
        }
        return ResponseUtil.success(deleteAccountTransResp);
    }

    @Override
    public ResponseData<QueryAccountTransParseRuleOperationLogResp> queryAccountTransParseRuleOperationLog(QueryAccountTransParseRuleOperationLogReq queryAccountTransParseRuleOperationLogReq) {

        PageInfo<OperationLogDo> operationLogDoPageInfo = unifyOperationLogRepository.listByBankCodeOrRuleIdStatus(OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_BIZ_TYPE, queryAccountTransParseRuleOperationLogReq.getBankCode(), queryAccountTransParseRuleOperationLogReq.getPageNo(), queryAccountTransParseRuleOperationLogReq.getPageSize());

        QueryAccountTransParseRuleOperationLogResp queryAccountTransParseRuleOperationLogResp = QueryAccountTransParseRuleOperationLogResp.builder()
                .total((int) operationLogDoPageInfo.getTotal())
                .data(buildAccountTransParseRuleOperationLogResp(operationLogDoPageInfo.getList()))
                .build();
        return ResponseUtil.success(queryAccountTransParseRuleOperationLogResp);
    }

    @Override
    public void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo, String startUid) {
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = JSONObject.parseArray(bpmTransBo.getBizData(), AccountTransInfoImportRuleConfigDo.class);

        if (TRANS_INFO_IMPORT_RULE_CONFIG_ADD_DIMENSION.equals(bpmTransBo.getBizDimension())) {
            // 新增
            List<AccountTransInfoImportRuleConfigDo> insertAccountTransInfoImportRuleConfigDoList = Lists.newArrayList();
            List<AccountTransInfoImportRuleConfigDo> updateAccountTransInfoImportRuleConfigDoList = Lists.newArrayList();
            accountTransInfoImportRuleConfigDoList.forEach(accountTransInfoImportRuleConfigDo -> {
                String bankCode = accountTransInfoImportRuleConfigDo.getBankCode();
                accountTransInfoImportRuleConfigDo.setExt2(AccountTransInfoImportRuleStatusEnum.APPROVED.getCode());
                AccountTransInfoImportRuleConfigDo bankCodeImportRuleDoDB = accountTransInfoImportRuleConfigRepository.getUkRuleTypeBankCode(AccountTransInfoImportRuleTypeEnum.BANK, bankCode, null);
                if (bankCodeImportRuleDoDB == null) {
                    // 新增
                    insertAccountTransInfoImportRuleConfigDoList.add(accountTransInfoImportRuleConfigDo);
                } else {
                    // 更新
                    accountTransInfoImportRuleConfigDo.setRuleId(bankCodeImportRuleDoDB.getRuleId());
                    accountTransInfoImportRuleConfigDo.setBankCode(null);
                    accountTransInfoImportRuleConfigDo.setBankName(null);
                    accountTransInfoImportRuleConfigDo.setCreatedBy(null);
                    updateAccountTransInfoImportRuleConfigDoList.add(accountTransInfoImportRuleConfigDo);
                }
            });

            // 解析规则持久化
            if (!CollectionUtils.isEmpty(insertAccountTransInfoImportRuleConfigDoList)) {
                accountTransInfoImportRuleConfigRepository.batchInsert(insertAccountTransInfoImportRuleConfigDoList);
                saveImportRuleConfigLog(insertAccountTransInfoImportRuleConfigDoList, ActionTypes.ADD, OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_ADD_ACTION_DESC, bpmTransBo, startUid);
            }
            if (!CollectionUtils.isEmpty(updateAccountTransInfoImportRuleConfigDoList)) {
                accountTransInfoImportRuleConfigRepository.batchUpdateByRuleTypeBankCodeKeySelective(updateAccountTransInfoImportRuleConfigDoList);
                saveImportRuleConfigLog(insertAccountTransInfoImportRuleConfigDoList, ActionTypes.UPDATE, OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ACTION_DESC, bpmTransBo, startUid);
            }
        } else if (TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_DIMENSION.equals(bpmTransBo.getBizDimension())) {
            // 更新
            accountTransInfoImportRuleConfigDoList.forEach(accountTransInfoImportRuleConfigDo -> {
                accountTransInfoImportRuleConfigDo.setExt2(AccountTransInfoImportRuleStatusEnum.APPROVED.getCode());
            });
            accountTransInfoImportRuleConfigRepository.batchUpdateByRuleTypeBankCodeKeySelective(accountTransInfoImportRuleConfigDoList);
            saveImportRuleConfigLog(accountTransInfoImportRuleConfigDoList, ActionTypes.UPDATE, OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ACTION_DESC, bpmTransBo, startUid);
        }
    }

    @Override
    public void bpmNoticeInfoRejected(BpmTransBo bpmTransBo, String startUid) {
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = JSONObject.parseArray(bpmTransBo.getBizData(), AccountTransInfoImportRuleConfigDo.class);
        Collection<String> bankCodes = CollectionUtils.collect(accountTransInfoImportRuleConfigDoList, AccountTransInfoImportRuleConfigDo::getBankCode);
        List<String> bankCodeList = Lists.newArrayList();
        bankCodeList.addAll(bankCodes);
        accountTransInfoImportRuleConfigRepository.updateApprovingStatusByRuleTypeBankCodeKey(AccountTransInfoImportRuleTypeEnum.BANK, bankCodeList, AccountTransInfoImportRuleStatusEnum.REJECTED);
        saveImportRuleConfigLog(accountTransInfoImportRuleConfigDoList, ActionTypes.UPDATE, OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ACTION_DESC, bpmTransBo, startUid);
    }

    private void saveImportRuleConfigLog(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList, String actionTypes, String actionDesc, BpmTransBo bpmTransBo, String startUid) {
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            return;
        }

        try {
            List<OperationLogDo> operationLogDoList = accountTransInfoImportRuleConfigDoList.stream()
                    .map(accountTransInfoImportRuleConfigDo -> {
                        OperationLogDo.AccountTransInfoImportRuleConfigOperationLogDetail detail = OperationLogDo.AccountTransInfoImportRuleConfigOperationLogDetail.builder()
                                .bpmOrderNo(bpmTransBo.getBpmOrderNo())
                                .bpmCreatedAt(bpmTransBo.getCreatedAt())
                                .bpmCreatedBy(bpmTransBo.getBizOwner())
                                .bpmUpdateAt(bpmTransBo.getFinshedAt())
                                .bpmUpdateBy(bpmTransBo.getManager())
                                .bpmOrderNoUrl(buildBpmOrderNoUrl(bpmTransBo.getBpmOrderNo(), startUid))
                                .build();
                        if (TaskStatusEnum.STATUS_APPROVED.name().equals(bpmTransBo.getBpmStatus())) {
                            detail.setBpmAuditStatus(AccountTransInfoImportRuleStatusEnum.APPROVED.getCode());
                        } else if (TaskStatusEnum.STATUS_REJECTED.name().equals(bpmTransBo.getBpmStatus())) {
                            detail.setBpmAuditStatus(AccountTransInfoImportRuleStatusEnum.REJECTED.getCode());
                        }

                        return OperationLogDo.builder()
                                .bizType(OperationLogDo.TRANS_INFO_IMPORT_RULE_CONFIG_BIZ_TYPE)
                                .bizNo(accountTransInfoImportRuleConfigDo.getBankCode())
                                .action(actionTypes)
                                .actionDesc(actionDesc)
                                .remark(JSONObject.toJSONString(detail))
                                .systemCode(OperationLogDo.SYSTEM_CODE)
                                .createdBy(OperationLogDo.SYSTEM_CODE)
                                .build();
                    })
                    .collect(Collectors.toList());

            unifyOperationLogRepository.batchInsert(operationLogDoList);
        } catch (Exception e) {
            log.info("saveImportRuleConfigLog error", e);
        }
    }

    private List<AccountTransParseRuleOperationLogResp> buildAccountTransParseRuleOperationLogResp(List<OperationLogDo> operationLogDoList) {
        if (CollectionUtils.isEmpty(operationLogDoList)) {
            return Lists.newArrayList();
        }

        return operationLogDoList.stream()
                .map(operationLogDo -> {
                            String remark = operationLogDo.getRemark();
                            OperationLogDo.AccountTransInfoImportRuleConfigOperationLogDetail detail = JSONObject.parseObject(remark, OperationLogDo.AccountTransInfoImportRuleConfigOperationLogDetail.class);
                            return AccountTransParseRuleOperationLogResp.builder()
                                    .createdAt(detail.getBpmCreatedAt())
                                    .createdBy(detail.getBpmCreatedBy())
                                    .bpmOrderNo(detail.getBpmOrderNo())
                                    .bpmOrderUrl(detail.getBpmOrderNoUrl())
                                    .bpmUpdateAt(detail.getBpmUpdateAt())
                                    .bpmUpdateBy(detail.getBpmUpdateBy())
                                    .bpmAuditStatus(detail.getBpmAuditStatus())
                                    .build();
                        }
                )
                .collect(Collectors.toList());
    }

    private String buildBpmOrderNoUrl(String bpmOrderNo, String uid) {
        return String.format(paymentConfigs.getBpmOrderJumpUrlTemplateConfig(), bpmOrderNo, uid);
    }
    
    private void submitProcess(String createdBy, List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            // 不需要审批
            return;
        }

        BizInfo bizInfo = buildBizInfo(TRANS_INFO_IMPORT_RULE_CONFIG_ADD_DIMENSION, createdBy, UUID.randomUUID().toString(), accountTransInfoImportRuleConfigDoList);
        String issue = String.format(TRANS_INFO_IMPORT_RULE_CONFIG_ADD_ISSUE, createdBy, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(accountTransInfoImportRuleConfigDoList, null, issue, TRANS_INFO_IMPORT_RULE_CONFIG_ADD_DESCRIPTION, TRANS_INFO_IMPORT_RULE_CONFIG_ADD_SUMMARY, ADD_OPERATION_TYPE_CODE);
        bpmService.synSubmitProcess(processInstanceReq, bizInfo);

        // 更新审批状态为审批中
        Collection<String> approvingBankCodes = CollectionUtils.collect(accountTransInfoImportRuleConfigDoList, AccountTransInfoImportRuleConfigDo::getBankCode);
        List<String> approvingBankCodeList = Lists.newArrayList();
        approvingBankCodeList.addAll(approvingBankCodes);
        accountTransInfoImportRuleConfigRepository.updateApprovingStatusByRuleTypeBankCodeKey(AccountTransInfoImportRuleTypeEnum.BANK, approvingBankCodeList, AccountTransInfoImportRuleStatusEnum.APPROVING);
    }

    private void submitUpdateProcess(String updateBy, List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            // 不需要审批
            return;
        }

        BizInfo bizInfo = buildBizInfo(TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_DIMENSION, updateBy, UUID.randomUUID().toString(), accountTransInfoImportRuleConfigDoList);
        String issue = String.format(TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ISSUE, updateBy, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        List<List<BPMDiyDTO>> diy = buildProcessDiy(accountTransInfoImportRuleConfigDoList);
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(accountTransInfoImportRuleConfigDoList, diy, issue, TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_DESCRIPTION, TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_SUMMARY, UPDATE_OPERATION_TYPE_CODE);
        bpmService.synSubmitProcess(processInstanceReq, bizInfo);

        // 更新审批状态为审批中
        Collection<String> approvingBankCodes = CollectionUtils.collect(accountTransInfoImportRuleConfigDoList, AccountTransInfoImportRuleConfigDo::getBankCode);
        List<String> approvingBankCodeList = Lists.newArrayList();
        approvingBankCodeList.addAll(approvingBankCodes);
        accountTransInfoImportRuleConfigRepository.updateApprovingStatusByRuleTypeBankCodeKey(AccountTransInfoImportRuleTypeEnum.BANK, approvingBankCodeList, AccountTransInfoImportRuleStatusEnum.APPROVING);
    }

    private List<List<BPMDiyDTO>> buildProcessDiy(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        return accountTransInfoImportRuleConfigDoList.stream()
                .map(accountTransInfoImportRuleConfigDo -> {
                    String ruleId = accountTransInfoImportRuleConfigDo.getRuleId();
                    AccountTransInfoImportRuleTypeEnum ruleTypeEnum = accountTransInfoImportRuleConfigDo.getRuleTypeEnum();
                    AccountTransInfoImportRuleConfigDo beforeAccountTransInfoImportRuleConfigDo = accountTransInfoImportRuleConfigRepository.getUkRuleTypeRuleId(ruleTypeEnum, ruleId);
                    return buildBpmDiyDTOList(beforeAccountTransInfoImportRuleConfigDo, accountTransInfoImportRuleConfigDo);
                })
                .collect(Collectors.toList());
    }

    private List<BPMDiyDTO> buildBpmDiyDTOList(AccountTransInfoImportRuleConfigDo beforeRuleConfigDo, AccountTransInfoImportRuleConfigDo afterRuleConfigDo) {

        List<BPMDiyDTO> diyDTOList = Lists.newArrayList();
        Class<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoClass = AccountTransInfoImportRuleConfigDo.class;
        Field[] declaredFields = accountTransInfoImportRuleConfigDoClass.getDeclaredFields();
        String beforeObj;
        String afterObj;
        for (Field declaredField : declaredFields) {
            declaredField.setAccessible(true);
            try {
                if (!paymentConfigs.getTransInfoImportRuleFieldEditShowBpmConfig().contains(declaredField.getName())) {
                    // 只展示配置内容的属性
                    continue;
                }
                Class<?> fieldTypeCalzz = declaredField.getType();
                if (AccountTransInfoImportRuleConfigDo.ColumnsMapping.class.equals(fieldTypeCalzz)) {
                    beforeObj = AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc((AccountTransInfoImportRuleConfigDo.ColumnsMapping) declaredField.get(beforeRuleConfigDo));
                    afterObj = AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc((AccountTransInfoImportRuleConfigDo.ColumnsMapping) declaredField.get(afterRuleConfigDo));
                } else if (BankSerialNumberSortEnum.class.equals(fieldTypeCalzz)) {
                    beforeObj = ((BankSerialNumberSortEnum) declaredField.get(beforeRuleConfigDo)).getDesc();
                    afterObj = ((BankSerialNumberSortEnum) declaredField.get(afterRuleConfigDo)).getDesc();
                } else if (AccountTransInfoImportRuleStatusEnum.class.equals(fieldTypeCalzz)) {
                    beforeObj = ((AccountTransInfoImportRuleStatusEnum) declaredField.get(beforeRuleConfigDo)).getDesc();
                    afterObj = ((AccountTransInfoImportRuleStatusEnum) declaredField.get(afterRuleConfigDo)).getDesc();
                } else if (AccountTransInfoImportRuleTypeEnum.class.equals(fieldTypeCalzz)) {
                    continue;
                } else if (Long.class.equals(fieldTypeCalzz)) {
                    beforeObj = String.valueOf(declaredField.get(beforeRuleConfigDo));
                    afterObj = String.valueOf(declaredField.get(afterRuleConfigDo));
                } else if (Date.class.equals(fieldTypeCalzz)) {
                    continue;
                } else {
                    beforeObj = ((String) declaredField.get(beforeRuleConfigDo));
                    afterObj = ((String) declaredField.get(afterRuleConfigDo));
                }

                ApiModelProperty annotation = declaredField.getAnnotation(ApiModelProperty.class);
                if (Objects.isNull(annotation)) {
                    continue;
                }
                BPMDiyDTO bpmDiyDTO = BPMDiyDTO.build(beforeObj, afterObj, annotation.value());
                if (Objects.isNull(bpmDiyDTO)) {
                    continue;
                }
                diyDTOList.add(bpmDiyDTO);
            } catch (Exception e) {
                log.info("buildBpmDiyDTOList error", e);
            }
        }
        return diyDTOList;
    }


    /**
     * 不需要审批保存交易明细导入规则
     * INIT状态 且 新增的规则配置：需要二次编辑，直接落库
     *
     * @param accountTransInfoImportRuleConfigDoList
     */
    private void saveOrUpdateAccountTransInfoImportRuleConfig(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList, String createdBy) {
        List<AccountTransInfoImportRuleConfigDo> insertAccountTransInfoImportRuleConfigDoList = Lists.newArrayList();
        List<AccountTransInfoImportRuleConfigDo> updateAccountTransInfoImportRuleConfigDoList = Lists.newArrayList();
        accountTransInfoImportRuleConfigDoList.forEach(accountTransInfoImportRuleConfigDo -> {
            String bankCode = accountTransInfoImportRuleConfigDo.getBankCode();
            AccountTransInfoImportRuleConfigDo bankCodeImportRuleDoDB = accountTransInfoImportRuleConfigRepository.getUkRuleTypeBankCode(AccountTransInfoImportRuleTypeEnum.BANK, bankCode, null);
            if (bankCodeImportRuleDoDB == null) {
                // 新增
                insertAccountTransInfoImportRuleConfigDoList.add(accountTransInfoImportRuleConfigDo);
            } else {
                // 更新
                accountTransInfoImportRuleConfigDo.setRuleId(bankCodeImportRuleDoDB.getRuleId());
                accountTransInfoImportRuleConfigDo.setBankCode(null);
                accountTransInfoImportRuleConfigDo.setBankName(null);
                accountTransInfoImportRuleConfigDo.setCreatedBy(null);
                updateAccountTransInfoImportRuleConfigDoList.add(accountTransInfoImportRuleConfigDo);
            }
        });

        // 1.不需要审批，直接生效
        if (!paymentSwitchConfig.getAccountTransImportRuleBpmSwitch()) {
            // 解析规则持久化
            if (!CollectionUtils.isEmpty(insertAccountTransInfoImportRuleConfigDoList)) {
                accountTransInfoImportRuleConfigRepository.batchInsert(insertAccountTransInfoImportRuleConfigDoList);
            }
            if (!CollectionUtils.isEmpty(updateAccountTransInfoImportRuleConfigDoList)) {
                accountTransInfoImportRuleConfigRepository.batchUpdateByRuleTypeBankCodeKeySelective(updateAccountTransInfoImportRuleConfigDoList);
            }
            return;
        }

        // 2.bpm 审批流程
        // 持久化待编辑规则
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoInitList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(insertAccountTransInfoImportRuleConfigDoList)) {
            // 初始化状态
            accountTransInfoImportRuleConfigDoInitList = insertAccountTransInfoImportRuleConfigDoList.stream()
                    .filter(accountTransInfoImportRuleConfigDo -> AccountTransInfoImportRuleStatusEnum.INIT.equals(accountTransInfoImportRuleConfigDo.getStatusEnum()))
                    .collect(Collectors.toList());
            accountTransInfoImportRuleConfigRepository.batchInsert(accountTransInfoImportRuleConfigDoInitList);
        }
        Collection<String> bankCodeInitList = CollectionUtils.collect(accountTransInfoImportRuleConfigDoInitList, AccountTransInfoImportRuleConfigDo::getBankCode);
        if (!CollectionUtils.isEmpty(updateAccountTransInfoImportRuleConfigDoList)) {
            // 初始化状态
            accountTransInfoImportRuleConfigDoInitList = updateAccountTransInfoImportRuleConfigDoList.stream()
                    .filter(accountTransInfoImportRuleConfigDo -> AccountTransInfoImportRuleStatusEnum.INIT.equals(accountTransInfoImportRuleConfigDo.getStatusEnum()))
                    .collect(Collectors.toList());
            accountTransInfoImportRuleConfigRepository.batchUpdateByRuleTypeBankCodeKeySelective(accountTransInfoImportRuleConfigDoInitList);
        }
        bankCodeInitList.addAll(CollectionUtils.collect(accountTransInfoImportRuleConfigDoInitList, AccountTransInfoImportRuleConfigDo::getBankCode));

        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoEnableList = accountTransInfoImportRuleConfigDoList.stream()
                // 初始化状态的不需要送审需要二次编辑，编辑后会发起bpm
                .filter(accountTransInfoImportRuleConfigDo -> !bankCodeInitList.contains(accountTransInfoImportRuleConfigDo.getBankCode()))
                .collect(Collectors.toList());
        submitProcess(createdBy, accountTransInfoImportRuleConfigDoEnableList);
    }

    /**
     * 过滤审批中配置
     *
     * @param accountTransInfoImportRuleConfigDoList
     * @return
     */
    private List<AccountTransInfoImportRuleConfigDo> filterApprovingConfig(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        Collection<String> bizCodes = CollectionUtils.collect(accountTransInfoImportRuleConfigDoList, AccountTransInfoImportRuleConfigDo::getBankCode);
        List<String> bizCodeList = Lists.newArrayList();
        bizCodeList.addAll(bizCodes);
        PageInfo<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoPageInfo = accountTransInfoImportRuleConfigRepository.listByBankCodeOrRuleIdStatus(AccountTransInfoImportRuleTypeEnum.BANK, bizCodeList, null, AccountTransInfoImportRuleStatusEnum.APPROVING, 1, 1000);
        if (Objects.isNull(accountTransInfoImportRuleConfigDoPageInfo)
                || CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoPageInfo.getList())) {
            return accountTransInfoImportRuleConfigDoList;
        }

        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoApprovingList = accountTransInfoImportRuleConfigDoPageInfo.getList();
        Collection<String> bizCodesApproving = CollectionUtils.collect(accountTransInfoImportRuleConfigDoApprovingList, AccountTransInfoImportRuleConfigDo::getBankCode);
        return accountTransInfoImportRuleConfigDoList.stream()
                .filter(accountImportRuleConfigDo -> !bizCodesApproving.contains(accountImportRuleConfigDo.getBankCode()))
                .collect(Collectors.toList());
    }

    private ProcessInstanceReq buildProcessInstanceReq(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList, Object diy, String issue, String description, String summary, String operationType) {
        Map<String, Object> variables = new HashMap<>();
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(TRANS_INFO_IMPORT_RULE_CONFIG_PROCESS_KEY)
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(issue)
                // 任务描述
                .description(description)
                //任务简要说明（用于移动端显示）
                .summary(summary)
                // 任务过期时间，Date类型
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        // 主表数据放到dataMap里面 K—表字段名
        Map<String, Object> dataMap = buildDataMap(accountTransInfoImportRuleConfigDoList, operationType);
        variables.put("dataMap", dataMap);
        variables.put("startUid", ParameterThreadLocal.getUid());
        if (ADD_OPERATION_TYPE_CODE.equals(operationType)) {
            Map<String, Object> data = new HashMap<>();
            List<Object> zDataList = new ArrayList<>();
            zDataList.add(data);
            data.put("BO_EU_SON_YHBZHZGGZ", buildAddZData(accountTransInfoImportRuleConfigDoList));
            variables.put("zdata", zDataList);
        }

        // 自定义格式
        List<Object> diyList = new ArrayList<>(1);
        Map<String, Object> diyMap = new HashMap<>();
        diyMap.put("children", diy);
        // groupName 无含义可以任意写,BPM 对接段要求传值
        // applyDate 取当前时间戳就行
        diyMap.put("applyDate", System.currentTimeMillis());
        diyMap.put("groupName", "非标准银行流水导入规则配置");
        diyList.add(diyMap);
        variables.put("diy", diyList);
        return processInstanceReq;
    }

    private Map<String, Object> buildDataMap(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList, String operationType) {
        Map<String, Object> dataMap = new HashMap<>(4);
        if (CollectionUtil.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            return dataMap;
        }
        dataMap.put("OPERATIONTYPE", operationType);
        return dataMap;
    }

    private List<Map<String, Object>> buildAddZData(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        if (CollectionUtil.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> zdata = new ArrayList<>(accountTransInfoImportRuleConfigDoList.size());
        accountTransInfoImportRuleConfigDoList.forEach(accountTransInfoImportRuleConfigDo -> {
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("bankName", accountTransInfoImportRuleConfigDo.getBankName());
            dataMap.put("bankSerialNumberSort", accountTransInfoImportRuleConfigDo.getBankSerialNumberSort().getDesc());
            dataMap.put("statusEnum", accountTransInfoImportRuleConfigDo.getStatusEnum().getDesc());
            dataMap.put("bankCardNo", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getBankCardNo()));
            dataMap.put("bankSerialNumber", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getBankSerialNumber()));
            dataMap.put("bankTransactionDate", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getBankTransactionDate()));
            dataMap.put("incurredAmount", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getIncurredAmount()));
            dataMap.put("loanType", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getLoanType()));
            dataMap.put("accountBalance", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getAccountBalance()));
            dataMap.put("purpose", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getPurpose()));
            dataMap.put("digest", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getDigest()));
            dataMap.put("oppositeAccount", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getOppositeAccount()));
            dataMap.put("oppositeName", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getOppositeName()));
            dataMap.put("oppositeOpeningBank", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getOppositeOpeningBank()));
            dataMap.put("valueDate", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getValueDate()));
            dataMap.put("transactionCode", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getTransactionCode()));
            dataMap.put("currency", AccountTransInfoImportRuleConfigDo.getColumnsMappingDesc(accountTransInfoImportRuleConfigDo.getCurrency()));
            zdata.add(dataMap);
        });
        return zdata;
    }

    private BizInfo buildBizInfo(String bizDimension, String bizOwner, String bizSerial, Object bizData) {
        BizInfo bizInfo = new BizInfo();
        bizInfo.setBizDimension(bizDimension);
        bizInfo.setBizOwner(bizOwner);
        bizInfo.setBizSerial(bizSerial);
        bizInfo.setBizData(JSON.toJSONString(bizData));
        return bizInfo;
    }

    private void saveAccountBalanceInfo(Map<String, Set<String>> accountIdTransDateListMap) {
        if (MapUtils.isEmpty(accountIdTransDateListMap)) {
            return;
        }

        accountIdTransDateListMap.forEach((accountId, transDateList) -> {
            if (CollectionUtils.isEmpty(transDateList)) {
                return;
            }
            List<AccountBalanceInfoDo> accountBalanceInfoDoList = transDateList.stream()
                    .map(transDateYmd -> {
                        Date startDate = DateUtil.stringToDate(transDateYmd, DateUtil.DATA_FORMAT_YMD);
                        Date endDate = DateUtil.stringToDate(transDateYmd + "235959", DateUtil.PATTERN);
                        PageInfo<AccountTransInfoDo> accountTransInfoDoPageInfo = accountTransInfoRepository.listByAccountIdStartEndDate(accountId, startDate, endDate, 1, 1, "bank_transaction_date desc, id ", "desc", null);
                        List<AccountTransInfoDo> accountTransInfoDoList = accountTransInfoDoPageInfo.getList();
                        if (CollectionUtils.isEmpty(accountTransInfoDoList)) {
                            return null;
                        }
                        // 交易日最后一条交易记录
                        AccountTransInfoDo accountTransInfoDo = accountTransInfoDoList.get(0);
                        AccountBalanceInfoDo accountBalanceDo = new AccountBalanceInfoDo();
                        accountBalanceDo.setAccountId(accountId);
                        accountBalanceDo.setBankTransactionDate(accountTransInfoDo.getBankTransactionDate());
                        accountBalanceDo.setAccountBalance(accountTransInfoDo.getAccountBalance());
                        accountBalanceDo.setBalanceUpdateTime(new Date());
                        return accountBalanceDo;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            accountBalanceInfoRepository.insertOrUpdateBatchSelect(accountBalanceInfoDoList);
        });
    }

    /**
     * 构建交易明细返回信息
     *
     * @param accountTransInfoDoPageInfo 账号交易明细
     * @param accountIdInfoMap           账号信息
     * @return
     */
    private List<AccountTransInfoResp> buildAccountTransInfoResp(PageInfo<AccountTransInfoDo> accountTransInfoDoPageInfo, Map<String, AccountInfoDo> accountIdInfoMap) {
        List<AccountTransInfoDo> accountTransInfoDoPageInfoList = accountTransInfoDoPageInfo.getList();
        if (CollectionUtils.isEmpty(accountTransInfoDoPageInfoList)) {
            // 交易明细信息不存在
            return Lists.newArrayList();
        }

        List<AccountTransInfoResp> accountTransInfoRespList = accountTransInfoDoPageInfoList.stream()
                .filter(accountTransInfoDo -> accountIdInfoMap.containsKey(accountTransInfoDo.getAccountId()))
                .map(accountTransInfoDo -> {
                    AccountInfoDo accountInfoDo = accountIdInfoMap.get(accountTransInfoDo.getAccountId());

                    AccountTransInfoResp accountTransInfoResp = AccountTransInfoResp.builder()
                            .bankCardNo(accountInfoDo.getAccountNo())
                            .bankCode(accountInfoDo.getBankType())
                            .bankName(accountInfoDo.getBankTypeName())
                            .bankSerialNumber(accountTransInfoDo.getBankSerialNumber())
                            .purpose(accountTransInfoDo.getPurpose())
                            .digest(accountTransInfoDo.getDigest())
                            .oppositeAccount(accountTransInfoDo.getOppositeAccount())
                            .oppositeName(accountTransInfoDo.getOppositeName())
                            .valueDate(accountTransInfoDo.getValueDate())
                            .bankTransactionDate(accountTransInfoDo.getBankTransactionDate())
                            .loanType(accountTransInfoDo.getLoanType().getCode())
                            .loanTypeDesc(accountTransInfoDo.getLoanType().getDesc())
                            .incurredAmount(accountTransInfoDo.getIncurredAmount())
                            .accountBalance(accountTransInfoDo.getAccountBalance())
                            .transactionCode(accountTransInfoDo.getTransactionCode())
                            .id(accountTransInfoDo.getId())
                            .build();
                    if (!Objects.isNull(accountTransInfoDo.getCurrency())) {
                        accountTransInfoResp.setCurrency(accountTransInfoDo.getCurrency().getCode());
                    }
                    return accountTransInfoResp;
                })
                .collect(Collectors.toList());
        return accountTransInfoRespList;
    }

    /**
     * 检查导入规则
     *
     * @param inputStream 导入规则文件
     * @return 错误信息
     */
    private ResponseData<AccountTransParseRuleFileUploadResp> checkImportRuleFileContent(InputStream inputStream) {

        List<ErrorMessageResp> errorMessageRespList = Lists.newArrayList();
        EasyExcel.read(inputStream, AccountTransInfoParseRuleConfigFileBo.class, new PageReadListener<AccountTransInfoParseRuleConfigFileBo>(dataList -> {
            for (AccountTransInfoParseRuleConfigFileBo accountTransInfoParseRuleConfigFileBo : dataList) {
                // 校验文件内容
                List<ErrorMessageResp> accountTransInfoParseRuleConfigErrorResp = checkFileContent(accountTransInfoParseRuleConfigFileBo);
                if (CollectionUtils.isEmpty(accountTransInfoParseRuleConfigErrorResp)) {
                    // 内容校验正确
                    continue;
                }
                // 内容异常
                errorMessageRespList.addAll(accountTransInfoParseRuleConfigErrorResp);
            }
        })).sheet().doRead();

        if (!CollectionUtils.isEmpty(errorMessageRespList)) {
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_CONTENT_ERROR
                    , AccountTransParseRuleFileUploadResp.builder()
                            .data(errorMessageRespList)
                            .build());
        }
        return null;
    }

    /**
     * 解析规则文件内容
     *
     * @param inputStream 规则文件内容
     * @return 规则文件do
     */
    private List<AccountTransInfoImportRuleConfigDo> parseImportRuleFile(InputStream inputStream, String createdBy) {

        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = Lists.newArrayList();

        EasyExcel.read(inputStream, AccountTransInfoParseRuleConfigFileBo.class, new PageReadListener<AccountTransInfoParseRuleConfigFileBo>(dataList -> {
            for (AccountTransInfoParseRuleConfigFileBo accountTransInfoParseRuleConfigFileBo : dataList) {
                AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = AccountTransInfoParseRuleConfigFileBo.convertAccountTransInfoParseRuleConfigFileBo2This(accountTransInfoParseRuleConfigFileBo, createdBy);
                if (!accountTransInfoParseRuleConfigFileBo.needAgainEdit()) {
                    // 不需要重新编辑，直接送审批
                    accountTransInfoImportRuleConfigDo.setStatusEnum(AccountTransInfoImportRuleStatusEnum.ENABLE);
                }
                accountTransInfoImportRuleConfigDoList.add(accountTransInfoImportRuleConfigDo);
            }
        })).sheet().doRead();

        return accountTransInfoImportRuleConfigDoList;
    }

    /**
     * 检查文件内容是否正确
     *
     * @param accountTransInfoParseRuleConfigFileBo 单条文件内容
     * @return 错误信息
     */
    private List<ErrorMessageResp> checkFileContent(AccountTransInfoParseRuleConfigFileBo accountTransInfoParseRuleConfigFileBo) {
        List<ErrorMessageResp> errorMessageRespList = Lists.newArrayList();

        String bankCodeName = accountTransInfoParseRuleConfigFileBo.getBankCodeName();
        String[] bankCodeNameArr = StringUtils.split(bankCodeName, "-");
        if (bankCodeNameArr == null || StringUtils.isAnyBlank(bankCodeNameArr[0], bankCodeNameArr[1])) {
            // 检查银行编码集银行名称是否合法
            ErrorMessageResp errorMessageResp = ErrorMessageResp.builder()
                    .bankCode(bankCodeNameArr[0])
                    .bankName(bankCodeNameArr[1])
                    .fieldName("*银行名称")
                    .message("银行名称格式错误")
                    .build();
            errorMessageRespList.add(errorMessageResp);
        }
        return errorMessageRespList;
    }

    /**
     * 检查数据文件内容是否异常
     *
     * @param inputStream                        数据文件
     * @param accountTransInfoFile2DoConvertRule 解析规则
     * @return 文件内容异常信息，null：文件内容符合规范
     */
    private ResponseData<AccountTransFileUploadResp> checkAccountTransInfoFileContent(InputStream inputStream, AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule) {
        List<ErrorMessageResp> errorMessageRespList = Lists.newArrayList();

        try {
            int headerRowNum = accountTransInfoFile2DoConvertRule.getHeaderRowNum();
            EasyExcel.read(inputStream, new CheckAccountTransInfoListener(accountInfoRepository, accountTransInfoRepository, errorMessageRespList, accountTransInfoFile2DoConvertRule, paymentConfigs)).sheet().headRowNumber(headerRowNum).doRead();
        } catch (Exception e) {
            log.info("saveTransInfoByFile check file content error", e);
        }

        if (!CollectionUtils.isEmpty(errorMessageRespList)) {
            AccountTransFileUploadResp accountTransFileUploadResp = AccountTransFileUploadResp.builder()
                    .data(errorMessageRespList)
                    .build();
            return ResponseUtil.fail(RespCodeEnum.ERR_TRANS_INFO_FILE_PARAMETERS, accountTransFileUploadResp);
        }
        return null;
    }

    /**
     * 构建解析规则对象
     *
     * @param inputStream                        数据文件
     * @param fileName                           文件名称
     * @param accountTransInfoImportRuleConfigDo 导入规则
     * @return 文件解析规则对象
     */
    private AccountTransInfoFile2DoConvertRule buildAccountTransInfoFile2DoConvertRule(InputStream inputStream, String fileName, AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo) {

        // <文件中表头，标准模版列>
        Map<String, TransInfoImportRuleTemplateEnum> fileHeadConfigRuleMapping = getFileHeadMapping(accountTransInfoImportRuleConfigDo);
        // <文件中表头, 数据列对应关系>
        Map<String, Integer> fileHeadIdxMapping = Maps.newHashMap();
        // 表头行
        Integer headerRowNum = fullHeadNum(inputStream, fileHeadConfigRuleMapping, fileHeadIdxMapping);

        return AccountTransInfoFile2DoConvertRule.builder()
                .accountTransInfoImportRuleConfigDo(accountTransInfoImportRuleConfigDo)
                .paymentConfigs(paymentConfigs)
                .fileHeadMapping(fileHeadConfigRuleMapping)
                .fileHeadIdxMapping(fileHeadIdxMapping)
                .fileName(fileName)
                .headerRowNum(headerRowNum)
                .build();
    }

    /**
     * 数据文件基本信息检查
     *
     * @param bucketName 桶名
     * @param folderPath 路径
     * @param fileNo     文件编号
     * @return 文件基本信息检查结果，null 则校验成功
     */
    private ResponseData<AccountTransFileUploadResp> checkDataFileBasicInfo(String bucketName, String folderPath, String fileNo) {
        if (!s3Service.doesObjectExist(bucketName, folderPath, fileNo)) {
            // 文件不存在
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_NOT_EXISTS);
        }

        return null;
    }

    /**
     * 检查导入规则是否正确
     *
     * @param accountTransInfoImportRuleConfigDo 导入规则
     * @return 导入规则信息检查结果，null 则校验成功
     */
    private ResponseData<AccountTransFileUploadResp> checkImportRuleInfo(AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo) {
        if (accountTransInfoImportRuleConfigDo == null) {
            // 导入规则不存在
            return ResponseUtil.fail(RespCodeEnum.ERR_IMPORT_RULE_NOT_EXIST);
        } else if (!AccountTransInfoImportRuleStatusEnum.ENABLE.equals(accountTransInfoImportRuleConfigDo.getStatusEnum())) {
            // 导入规则未启用状态
            return ResponseUtil.fail(RespCodeEnum.ERR_IMPORT_RULE_NOT_ENABLE);
        }

        return null;
    }

    /**
     * 获取表头行号 及 规则配置中列和字段下表映射关系
     *
     * @param inputStream        文件输入流
     * @param fileHeadMapping    <数据文件表头, 标准模版列>
     * @param fileHeadIdxMapping <数据文件表头, 数据列对应下标>
     */
    private Integer fullHeadNum(InputStream inputStream, Map<String, TransInfoImportRuleTemplateEnum> fileHeadMapping, Map<String, Integer> fileHeadIdxMapping) {
        Set<String> headConfigSet = fileHeadMapping.keySet();
        List<String> allHeadConfigList = Lists.newArrayList();
        for (String headConfig : headConfigSet) {
            if (StringUtils.isBlank(headConfig)) {
                continue;
            }
            if (headConfig.contains(",")) {
                String[] headConfigArr = StringUtils.split(headConfig, ",");
                allHeadConfigList.add(StringUtil.cleanCellContent(headConfigArr[0]));
                allHeadConfigList.add(StringUtil.cleanCellContent(headConfigArr[1]));
                continue;
            }
            if (headConfig.contains("，")) {
                String[] headConfigArr = StringUtils.split(headConfig, "，");
                allHeadConfigList.add(StringUtil.cleanCellContent(headConfigArr[0]));
                allHeadConfigList.add(StringUtil.cleanCellContent(headConfigArr[1]));
                continue;
            }
            allHeadConfigList.add(StringUtil.cleanCellContent(headConfig));
        }

        try {
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            // 数据文件表头默认存在在前10行
            int headRowNumLimit = sheet.getLastRowNum() >= 10 ? 10 : sheet.getLastRowNum();

            for (int i = 0; i <= headRowNumLimit; i++) {
                Row row = sheet.getRow(i);
                List<String> rowContentIdxContentList = new ArrayList<>();
                if (Objects.isNull(row)) {
                    continue;
                }
                Iterator<Cell> cellIterator = row.cellIterator();
                while (cellIterator.hasNext()) {
                    Cell cell = cellIterator.next();
                    rowContentIdxContentList.add(StringUtil.cleanCellContent(formatter.formatCellValue(cell)));
                }
                if (CollectionUtils.isEmpty(rowContentIdxContentList)) {
                    continue;
                }
                if (rowContentIdxContentList.containsAll(allHeadConfigList)) {
                    allHeadConfigList.forEach(headConfig -> {
                        int idx = rowContentIdxContentList.indexOf(headConfig);
                        fileHeadIdxMapping.put(StringUtil.cleanCellContent(headConfig), idx);
                    });
                    return i + 1;
                }

                log.info("fullHeadNum dataFileRowNum={}, dataFileHeadList={}, configHeadList={}", (i + 1), rowContentIdxContentList, allHeadConfigList);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private Map<String, TransInfoImportRuleTemplateEnum> getFileHeadMapping(AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo) {

        Map<String, TransInfoImportRuleTemplateEnum> configHead = Maps.newHashMap();
        Class<? extends AccountTransInfoImportRuleConfigDo> clazz = accountTransInfoImportRuleConfigDo.getClass();
        for (Field declaredField : clazz.getDeclaredFields()) {
            declaredField.setAccessible(true);
            if (AccountTransInfoImportRuleConfigDo.ColumnsMapping.class.equals(declaredField.getType())) {
                try {
                    AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = (AccountTransInfoImportRuleConfigDo.ColumnsMapping) declaredField.get(accountTransInfoImportRuleConfigDo);
                    ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
                    AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
                    if (ConverRuleEnum.FILE_FIELD.equals(defaultRuleEnum)) {
                        // 从文件中读取

                        String ruleValue = convertRuleConfig.getRuleValue();
                        String sourceHeaderName = columnsMapping.getSourceHeaderName();

                        configHead.put(ruleValue, TransInfoImportRuleTemplateEnum.getByTemplateFieldName(sourceHeaderName));
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return configHead;
    }
}
