package cn.caijiajia.payment.mgr.service.account.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.payment.client.feign.oss.OssServiceClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.*;
import cn.caijiajia.payment.client.wrapper.oss.FileUploadRequest;
import cn.caijiajia.payment.common.bo.mgr.account.AccountBpmResBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountExtBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransExportBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BPMConstant;
import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.*;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoReq;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoResp;
import cn.caijiajia.payment.common.req.paymgr.account.*;
import cn.caijiajia.payment.common.resp.account.ApplyOpenAccountResp;
import cn.caijiajia.payment.common.resp.account.QueryAccountInitResp;
import cn.caijiajia.payment.common.resp.paymgr.account.*;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.*;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.*;
import cn.caijiajia.payment.util.*;
import cn.caijiajia.trade.common.bpm.bo.BizInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import cn.caijiajia.trade.common.bpm.bo.SubmitProcessOutput;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 账户管理服务实现
 *
 * @author: wuqingwu
 * @create: 2025/04/29 15:47
 */
@Service
@Slf4j
public class AccountManageServiceImpl implements AccountManageService {

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IAccountLogRepository accountLogRepository;

    @Autowired
    private IAccountFileRepository accountFileRepository;

    @Autowired
    private IAccountDetailRepository accountDetailRepository;

    @Autowired
    private BPMService bpmService;
    @Autowired
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;

    @Autowired
    private OssServiceClient ossServiceClient;
    @Value("${payment.oss.bucketname}")
    private String paymentBucketName;
    @Autowired
    private BizCodeService bizCodeService;
    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * 申请开户
     * 1、保存数据库
     * 2、发起bpm工单
     * 3、更新bpm工单号
     * 4、响应处理
     *
     * @param req 请求对象
     * @return 开户结果
     */
    @Override
    public ApplyOpenAccountResp applyOpenAccount(ApplyOpenAccountReq req) {

        //开户校验
        checkAccount(req);
        //保存数据库
        AccountDo accountDo = insertAccount(req);
        //发起bpm工单
        AccountBpmResBo accountBpmResBo = openAccountBPMFlow(accountDo);
        //更新数据库
        accountRepository.updateByAccountId(AccountDo.builder()
                .accountId(accountDo.getAccountId())
                .accountStatus(AccountStatus.APPROVING)
                .statusDesc(AccountStatus.APPROVING.getDesc())
                .workOrderNo(accountBpmResBo.getWorkOrderNo())
                .extInfo(AccountExtBo.builder().processInstId(accountBpmResBo.getProcessInstId()).build())
                .build());
        return ApplyOpenAccountResp.builder().accountStatus(AccountStatus.APPROVING.name()).workOrderNo(accountBpmResBo.getWorkOrderNo()).build();

  }


    /**
     * 开户申请校验
     * @param req 请求信息
     */
    private void checkAccount(ApplyOpenAccountReq req) {
        //失败状态忽略，允许重新发起开户
        List<AccountDo> accountDos = accountRepository.getByAccountSubject(req.getAccountSubject())
                .stream().filter(item -> !AccountStatus.FAILED.equals(item.getAccountStatus())).collect(Collectors.toList());
        //主体不存在，
        if(CollectionUtils.isEmpty(accountDos)){
            //入参存在主账户编号
            if(StringUtils.isNotBlank(req.getMainAccountId())){
                throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
            }
            return;
        }
        //主体存在
        //主体存在，只能携带主账户编号进行二次开户
        if(StringUtils.isBlank(req.getMainAccountId())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_EXIST_ERROR);
        }
        AccountDo accountDo = accountDos.stream().filter(item -> Indicator.Y.equals(item.getMainAccount())).collect(Collectors.toList()).get(0);
        //必须存在主账户 且 主账户为成功状态才允许进行二次开户
        if(accountDo == null || !AccountStatus.SUCCESS.equals(accountDo.getAccountStatus())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        //如果入参主账户编号和该主体的主账号编号不一致,拦截
        if(!req.getMainAccountId().equals(accountDo.getAccountId())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }

    }

    /**
     * 保存账户信息
     *
     * @param req 开户请求
     * @return 账户信息
     */
    private AccountDo insertAccount(ApplyOpenAccountReq req) {
        AccountDo accountDo = AccountDo.builder()
                .accountId(IDUtils.genUUID())
                .accountSubject(req.getAccountSubject())
                .accountRole(req.getAccountRole())
                .accountChannel(req.getAccountChannel())
                .accountName(req.getAccountName())
                .accountStatus(AccountStatus.INIT)
                .statusDesc(AccountStatus.INIT.getDesc())
                .mainAccountId(req.getMainAccountId())
                .mainAccount(Indicator.N)
                .accountEnabled(Indicator.N)
                .remark(req.getRemark())
                .createdBy(req.getCreatedBy())
                .updatedBy(req.getCreatedBy())
                .build();
        if(StringUtils.isBlank(req.getMainAccountId())){
            accountDo.setMainAccount(Indicator.Y);
            accountDo.setMainAccountId(accountDo.getAccountId());
        }
        accountRepository.insertSelective(accountDo);
        return accountDo;
    }


    /**
     * 开户资料上传
     * @param req 请求信息
     * @return url 文件地址
     */
    @Override
    public String fileUpload(FileUploadReq req) {
        //1、文件属性处理
        MultipartFile file = req.getFile();
        if(file == null || StringUtils.isBlank(file.getOriginalFilename())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_FILE_UPLOAD_ERROR);
        }
        // 文件唯一编号
        String fileNo = UUID.randomUUID().toString().replace("-", "");
        // 文件名称
        String fileName = String.join(CommonConst.KEY_JOIN,fileNo,file.getOriginalFilename());

        //2、文件上传
        String filetUrl = null;
        String fileDigest = null;
        try {
            //文件上传OSS  外部sdk
            filetUrl = ossServiceClient.fileUpload(FileUploadRequest.builder()
                    .bucketName(paymentBucketName)
                    .folderName(CommonConst.ACCOUNT_FILE_URL)
                    .keyName(fileName)
                    .inputStream(file.getInputStream())
                    .contentType(file.getContentType())
                    .build());
            //计算文件摘要MD5值
            fileDigest = SignUtil.generateMD5(file.getInputStream());
        } catch (Exception e) {
            // 文件上传失败
            log.warn("账户文件上传异常:{}", fileName, e);
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_FILE_UPLOAD_ERROR);
        }

        //3、保存数据库
        //同一账户、同一类型只有一份文件
        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(req.getAccountId(), Lists.newArrayList(req.getFileType()));
        if(CollectionUtils.isEmpty(accountFileDos)){
            //保存数据库
            accountFileRepository.insertSelective(AccountFileDo.builder()
                    .accountId(req.getAccountId())
                    .fileDigest(fileDigest)
                    .fileName(fileName)
                    .fileNo(fileNo)
                    .bucketName(paymentBucketName)
                    .fileType(req.getFileType())
                    .ossUrl(filetUrl)
                    .createBy(req.getCreateBy())
                    .build());
            return filetUrl;
        }
        AccountFileDo accountFileDo = accountFileDos.get(0);
        accountFileRepository.updFileByFileNo(AccountFileDo.builder()
                .fileDigest(fileDigest)
                .fileName(fileName)
                .fileNo(accountFileDo.getFileNo())
                .bucketName(paymentBucketName)
                .fileType(req.getFileType())
                .ossUrl(filetUrl)
                .outPath(StringUtils.EMPTY)
                .ftpPath(StringUtils.EMPTY)
                .outBizSerial(StringUtils.EMPTY)
                .createBy(req.getCreateBy())
                .build());
        //返回
        return filetUrl;
    }

    /**
     * 提交开户
     * @param req 请求对象
     */
    @Override
    public void submitOpenAccount(SubmitOpenAccountReq req) {
        AccountDo accountDo = checkAndGetAccount(req.getAccountId());

        //启动bizflow流程
        OpenAccountContext openAccountContext = buildOpenAccountContext(req, accountDo);
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizSerial(openAccountContext.getBizSerial())
                .bizKey(BizFlowKeyCode.APPLY_OPEN_ACCOUNT.getBizKey())
                .facts(Maps.newHashMap())
                .build();
        BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> openAccountContext).getBizflowResp();
        if(BizFlowStatus.ERROR.equals(bizflowResp.getResult())){
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_OPEN_BF_ERROR,
                    String.format(ErrorRspCodeEnum.ACCOUNT_OPEN_BF_ERROR.getMsg(),bizflowResp.getMessage()));
        }

    }

    /**
     * 获取账户并校验账户
     * @param accountId 账户id
     * @return 账户
     */
    private AccountDo checkAndGetAccount(String accountId) {
        AccountDo accountDo = accountRepository.getByAccountId(accountId);
        //只允许新开户、开户失败后重新开户时通过
        if(accountDo == null || !(AccountStatus.PRE_SUBMIT.equals(accountDo.getAccountStatus())
                || AccountStatus.FAILED.equals(accountDo.getAccountStatus()))){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        return accountDo;
    }

    /**
     * 构建开户流程上线文参数
     *
     * @param req       开户请求信息
     * @param accountDo 账户
     * @return 开户上下文信息
     */
    private OpenAccountContext buildOpenAccountContext(SubmitOpenAccountReq req, AccountDo accountDo) {
        AccountDetailDo accountDetailDo = AccountMapping.INSTANCE.convertAccountDetailDo(req);

        return OpenAccountContext.builder()
                .accountDetailDo(accountDetailDo)
                .accountId(accountDo.getAccountId())
                .bizSerial(IDUtils.genUUID())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()))
                .build();
    }

    /**
     * 金额验证
     * @param req 请求对象
     */
    @Override
    public void accountVerify(AccountVerifyReq req) {

        AccountDo accountDo = accountRepository.getByAccountId(req.getAccountId());
        if(accountDo == null){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }

        AccountVerifyRequest accountVerifyRequest = rebuildRequest(req,accountDo);

        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());
        accountVerifyRequest.setAmount(req.getAmount());
        accountVerifyRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));


        accountVerifyRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        accountVerifyRequest.setMerchantId(bizCodeConfig.getMerchantId());

        AccountVerifyResponse accountVerifyResponse = accountManagePayGwClient.accountVerify(accountVerifyRequest);

        if(!TransResultStatus.SUCCESS.equals(accountVerifyResponse.getTransResultStatusEnum())){
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_AMOUNT_VERIFY_ERROR,
                                                    String.format(ErrorRspCodeEnum.ACCOUNT_AMOUNT_VERIFY_ERROR.getMsg(),accountVerifyResponse.getThirdPartyMessage()));
        }
    }

    /**
     * 构建账户验证请求
     * @param req 请求对象
     * @param accountDo 账户对象
     * @return 账户验证请求
     */
    private AccountVerifyRequest rebuildRequest(AccountVerifyReq req, AccountDo accountDo) {
        AccountVerifyRequest accountVerifyRequest = new AccountVerifyRequest();
        //开户验证
        if(Indicator.Y.equals(req.getOpenFlag())){
            if(!AccountStatus.PRE_VERIFY.equals(accountDo.getAccountStatus())){
                throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
            }
            AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(req.getAccountId());

            accountVerifyRequest.setOrigBizSerial(accountDo.getOutBizSerial());
            accountVerifyRequest.setOrigTransDate(accountDetailDo.getUpdatedAt());
            return accountVerifyRequest;
        }
        //修改银行账户验证
        List<AccountLogDo> accountLogDos = accountLogRepository.selectByAccIdAndTypesAndStatus(accountDo.getAccountId(), Lists.newArrayList(AccountOperationType.EDIT_ACCOUNT), AccountStatus.PRE_VERIFY);
        if(CollectionUtils.isEmpty(accountLogDos) || accountLogDos.size() > 1){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        AccountLogExtBo logExtBo = accountLogDos.get(0).fetchExtInfo();
        accountVerifyRequest.setOrigBizSerial(logExtBo.getOutBizSerial());
        accountVerifyRequest.setOrigTransDate(logExtBo.getUpdateDate());

        return accountVerifyRequest;

    }

    /**
     * 查询账户列表
     * @param req 请求对象
     * @return 账户列表
     */
    @Override
    public QueryAccountListResp queryAccountList(QueryAccountListReq req) {
        PagingResult<AccountVo> accountPage = accountRepository.queryPageList(req);
        return AccountMapping.INSTANCE.convertQueryAccountListResp(accountPage);
    }

    /**
     * 管理页查询初始化信息
     * @param req 请求对象
     * @return 初始化信息
     */
    @Override
    public QueryAccountInitResp queryAccountInitInfo(QueryAccountInitReq req) {
        List<QueryAccountInitResp.KeyValueVo> accountRoleList = Arrays.stream(AccountRole.values()).map(item -> {
            return QueryAccountInitResp.KeyValueVo.builder().code(item.name()).desc(item.getDesc()).build();
        }).collect(Collectors.toList());

        List<QueryAccountInitResp.KeyValueVo> accountEnabledList = Arrays.stream(Indicator.values()).map(item -> {
            return QueryAccountInitResp.KeyValueVo.builder().code(item.name()).desc(item.getAccountDesc()).build();
        }).collect(Collectors.toList());

        List<QueryAccountInitResp.KeyValueVo> transTypeList = Lists.newArrayList();
        paymentConfigs.getSmbpayclTransTypeMap().forEach((key,value) -> {
            transTypeList.add(QueryAccountInitResp.KeyValueVo.builder().code(key).desc(value).build());
        });


        //响应对象
        QueryAccountInitResp accountInitResp = QueryAccountInitResp.builder()
                .accountRoleList(accountRoleList)
                .accountEnabledList(accountEnabledList)
                .transTypeList(transTypeList)
                .build();

        List<AccountDo> accountDos = accountRepository.queryAccountList(req);
        if(CollectionUtils.isEmpty(accountDos)){
            return accountInitResp;
        }

        accountInitResp.setAccountVoList(AccountMapping.INSTANCE.convertAccountVoList(accountDos));
        return accountInitResp;
    }

    /**
     * 二次开户
     * @param accountDo 账户对象
     */
    @Override
    public void secondOpenAccount(AccountDo accountDo) {

        OpenAccountContext openAccountContext = OpenAccountContext.builder().accountId(accountDo.getAccountId()).bizSerial(IDUtils.genUUID()).build();
        HashMap<String, Object> facts = Maps.newHashMap();
        facts.put(BizFlowMgrConstants.SECOND_OPEN_ACCOUNT,Boolean.TRUE);
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizSerial(openAccountContext.getBizSerial())
                .bizKey(BizFlowKeyCode.APPLY_OPEN_ACCOUNT.getBizKey())
                .facts(facts)
                .build();
        //同步不处理执行结果，等待后续查询
        bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> openAccountContext).getBizflowResp();
    }


    /**
     * 二次开户成功后更新资料，从主账户复制一份给子账户
     * @param accountDo 账户
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public void refreshSecondAccountInfo(AccountDo accountDo) {

        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(accountDo.getMainAccountId(), null);
        accountFileDos.forEach(item -> {
            item.setFileNo(IDUtils.genUUID());
            item.setCreateBy(accountDo.getCreatedBy());
            item.setAccountId(accountDo.getAccountId());
            item.setCreatedAt(null);
            item.setUpdatedAt(null);
            accountFileRepository.insertSelective(item);
        });
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(accountDo.getMainAccountId());
        accountDetailDo.setAccountId(accountDo.getAccountId());
        accountDetailDo.setCreatedAt(null);
        accountDetailDo.setUpdatedAt(null);
        accountDetailRepository.insertOrUpd(accountDetailDo);
    }

    /**
     * 保存账户资料
     * @param req 请求
     */
    @Override
    public void saveAccountDetail(SaveAccountDetailReq req) {
        checkAndGetAccount(req.getAccountId());
        AccountDetailDo accountDetailDo = AccountMapping.INSTANCE.convertAccountDetailDo(req);
        accountDetailRepository.insertOrUpd(accountDetailDo);
    }

    /**
     * 查询账户详情
     * @param accountId 账户编号
     * @return 账户详情
     */
    @Override
    public AccountFullInfoResp queryAccountFullInfo(String accountId) {
        AccountDo accountDo = accountRepository.getByAccountId(accountId);
        if(accountDo == null){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        AccountFullInfoResp accountFullInfoResp = AccountMapping.INSTANCE.convertAccountFullInfoResp(accountDo);
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(accountId);
        if(accountDetailDo != null){
            accountFullInfoResp.setAccountDetailVo(AccountMapping.INSTANCE.convertAccountDetailVo(accountDetailDo));
        }
        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(accountId, null);
        if(CollectionUtils.isNotEmpty(accountFileDos)){
            accountFullInfoResp.setAccountFileVoList(AccountMapping.INSTANCE.convertAccountFileVoList(accountFileDos));
        }
        return accountFullInfoResp;
    }

    /**
     * 查询账户余额列表
     * @param req 请求对象
     * @return 响应对象
     */
    @Override
    public AccountBalanceListResp queryAccountBalanceList(QueryAccountBalanceListReq req) {
        PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo = accountBalanceInfoRepository.listByAccountIdStartEndDate(req.getAccountId(), null, null, req.getPageNum(), req.getPageSize(), "created_at", "desc");
        AccountBalanceListResp accountBalanceListResp = AccountMapping.INSTANCE.convertAccountBalanceResp(accountBalanceInfoDoPageInfo);
        if(accountBalanceListResp == null || CollectionUtils.isEmpty(accountBalanceListResp.getRecords())){
            return accountBalanceListResp;
        }
        //渠道账户号查询
        List<String> accountIds = accountBalanceListResp.getRecords().stream().map(AccountBalanceVo::getAccountId).collect(Collectors.toList());
        List<AccountDo> accountDos = accountRepository.getByAccountIds(accountIds);
        if(CollectionUtils.isNotEmpty(accountDos)){
            Map<String, String> accountDoMap = accountDos.stream().collect(Collectors.toMap(AccountDo::getAccountId, AccountDo::getChannelAccountNo));
            accountBalanceListResp.getRecords().forEach(item -> {
               item.setChannelAccountNo(accountDoMap.get(item.getAccountId()));
            });
        }
        return accountBalanceListResp;
    }

    /**
     * 查询账户余额
     * @param accountId 账户id
     * @param operator 操作人
     * @return 可用金额
     */
    @Override
    public Long queryAccountBalance(String accountId,String operator) {
        AccountDo accountDo = accountRepository.getByAccountId(accountId);
        if(accountDo == null){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }

        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());

        //发起余额查询
        AccountBalanceRequest accountBalanceRequest = new AccountBalanceRequest();

        accountBalanceRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        accountBalanceRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        accountBalanceRequest.setMerchantId(bizCodeConfig.getMerchantId());

        accountBalanceRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
        accountBalanceRequest.setChannelMemberNo(accountDo.getChannelMemberNo());
        AccountBalanceResponse accountBalanceResponse = accountManagePayGwClient.queryAccountBalance(accountBalanceRequest);
        if(!TransResultStatus.SUCCESS.equals(accountBalanceResponse.getTransResultStatusEnum())){
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_BALANCE_QUERY_ERROR,accountBalanceResponse.getThirdPartyMessage());
        }
        AccountBalanceInfoDo accountBalanceInfoDo = rebuildAccBalanceDo(accountId,accountBalanceResponse,operator);
        accountBalanceInfoRepository.insertOrUpdateBatchSelect(Lists.newArrayList(accountBalanceInfoDo));
        return accountBalanceInfoDo.getAvailableBalance();
    }

    /**
     * 同步清分账户余额
     *
     * @param syncAccountBalanceInfoReq 请求对象
     * @return 响应对象
     */
    @Override
    public SyncAccountBalanceInfoResp syncClAccountBalanceInfo(SyncAccountBalanceInfoReq syncAccountBalanceInfoReq) {

        // 1.查询账户信息
        AccountDo accountDo = getOpenSuccessAccountInfo(syncAccountBalanceInfoReq.getAccountNo());

        // 2.从渠道方查询账户余额信息
        AccountBalanceResponse accountBalanceResponse = queryChannelAccountBalance(accountDo);

        // 3.保存账户余额信息
        AccountBalanceInfoDo accountBalanceInfoDo = rebuildAccBalanceDo(accountDo.getAccountId(), accountBalanceResponse, syncAccountBalanceInfoReq.getOperator());
        saveAccountBalanceInfo(accountBalanceInfoDo);

        // 4.构建响应对象
        return buildSyncAccountBalanceInfoResp(accountBalanceInfoDo);
    }

    /**
     * 获取已开户成功的账户信息
     *
     * @param accountNo 渠道账户编号
     * @return 账户信息
     */
    private AccountDo getOpenSuccessAccountInfo(String accountNo) {
        QueryAccountInitReq queryAccountInitReq = QueryAccountInitReq.builder()
                .accountStatusList(Lists.newArrayList(AccountStatus.SUCCESS))
                .channelAccountNo(accountNo)
                .build();
        List<AccountDo> accountDos = accountRepository.queryAccountList(queryAccountInitReq);
        if (CollectionUtils.isEmpty(accountDos) || accountDos.size() > 1) {
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }

        return accountDos.get(0);
    }

    /**
     * 查询渠道账户余额
     *
     * @param accountDo 账户对象
     * @return 账户余额响应对象
     */
    private AccountBalanceResponse queryChannelAccountBalance(AccountDo accountDo) {
        // 渠道配置信息
        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());

        // 发起余额查询
        AccountBalanceRequest accountBalanceRequest = new AccountBalanceRequest();
        accountBalanceRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        accountBalanceRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        accountBalanceRequest.setMerchantId(bizCodeConfig.getMerchantId());
        accountBalanceRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
        accountBalanceRequest.setChannelMemberNo(accountDo.getChannelMemberNo());
        AccountBalanceResponse accountBalanceResponse = accountManagePayGwClient.queryAccountBalance(accountBalanceRequest);
        if (!TransResultStatus.SUCCESS.equals(accountBalanceResponse.getTransResultStatusEnum())) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_BALANCE_QUERY_ERROR, accountBalanceResponse.getThirdPartyMessage());
        }

        return accountBalanceResponse;
    }

    /**
     * 保存账户余额信息
     *
     * @param accountBalanceInfoDo 账户余额信息对象
     */
    private void saveAccountBalanceInfo(AccountBalanceInfoDo accountBalanceInfoDo) {
        accountBalanceInfoRepository.insertOrUpdateBatchSelect(Lists.newArrayList(accountBalanceInfoDo));
    }

    /**
     * 构建同步清分账户余额响应对象
     *
     * @param accountBalanceInfoDo 账户余额信息对象
     * @return 同步清分账户余额响应对象
     */
    private SyncAccountBalanceInfoResp buildSyncAccountBalanceInfoResp(AccountBalanceInfoDo accountBalanceInfoDo) {
        SyncAccountBalanceInfoResp syncAccountBalanceInfoResp = new SyncAccountBalanceInfoResp();

        AccountBalanceVo accountBalanceVo = AccountBalanceVo.builder()
                .accountId(accountBalanceInfoDo.getAccountId())
                .accountBalance(accountBalanceInfoDo.getAccountBalance())
                .availableBalance(accountBalanceInfoDo.getAvailableBalance())
                .frozenBalance(accountBalanceInfoDo.getFrozenBalance())
                .onWayBalance(accountBalanceInfoDo.getOnWayBalance())
                .build();
        syncAccountBalanceInfoResp.setAccountBalanceVo(accountBalanceVo);

        return syncAccountBalanceInfoResp;
    }

    /**
     * 开户工单审批完成处理
     * @param bpmNoticeInfo 审批结果
     */
    @Override
    public void dealOpenAccountResult(BpmNoticeInfo bpmNoticeInfo) {
        //校验状态
        if(!TaskStatusEnum.STATUS_APPROVED.name().equals(bpmNoticeInfo.getStatus())
                    && !TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            log.warn("审批工单号:{},非终态,status:{}",bpmNoticeInfo.getOrderNo(),bpmNoticeInfo.getStatus());
            return;
        }
        //查询账户
        AccountDo accountDo = accountRepository.getByWorkOrderNo(bpmNoticeInfo.getOrderNo());
        if(accountDo == null || !AccountStatus.APPROVING.equals(accountDo.getAccountStatus())){
            log.warn("审批工单号:{},不存在或状态异常",bpmNoticeInfo.getOrderNo());
            return;
        }
        //审批拒绝
        if(TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            accountRepository.updateByAccountId(AccountDo.builder().accountId(accountDo.getAccountId())
                    .accountStatus(AccountStatus.FAILED)
                    .statusDesc("审批拒绝")
                    .build());
            return;
        }
        //审批通过
        accountRepository.updateByAccountId(AccountDo.builder().accountId(accountDo.getAccountId())
                .accountStatus(AccountStatus.PRE_SUBMIT)
                .statusDesc(AccountStatus.PRE_SUBMIT.getDesc())
                .build());

        //如果是 二次开户，此时需要调用苏商二次开户。
        if(Indicator.Y.equals(accountDo.getMainAccount())){
            //发起二次开户流程
            secondOpenAccount(accountDo);
        }
    }

    /**
     * 启用账户、停用账户
     * @param enabledAccountReq 请求对象
     */
    @Override
    public String enabledAccount(EnabledAccountReq enabledAccountReq) {
        //查询账户
        AccountDo accountDo = accountRepository.getByAccountId(enabledAccountReq.getAccountId());
        //校验状态
        if(accountDo == null || enabledAccountReq.getEnabledFlag().equals(accountDo.getAccountEnabled())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        //校验账户是否存在流程中工单
        List<AccountLogDo> accountLogDos = accountLogRepository.selectByAccIdAndTypesAndStatus(enabledAccountReq.getAccountId(), Lists.newArrayList(AccountOperationType.ENABLE_ACCOUNT, AccountOperationType.DISABLE_ACCOUNT), AccountStatus.APPROVING);
        if(CollectionUtils.isNotEmpty(accountLogDos)){
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_ENABLED_ERROR,String.format(ErrorRspCodeEnum.ACCOUNT_ENABLED_ERROR.getMsg(),accountLogDos.get(0).getWorkOrderNo()));
        }
        //发起bpm流程
        AccountBpmResBo accountBpmResBo = startBpmFlow(enabledAccountReq,accountDo);
        //记录日志
        accountLogRepository.insertSelective(AccountLogDo.builder()
                        .accountId(accountDo.getAccountId())
                        .workOrderNo(accountBpmResBo.getWorkOrderNo())
                        .operationType(Indicator.Y.equals(enabledAccountReq.getEnabledFlag()) ? AccountOperationType.ENABLE_ACCOUNT : AccountOperationType.DISABLE_ACCOUNT)
                        .status(AccountStatus.APPROVING.name())
                        .message(AccountStatus.APPROVING.getDesc())
                        .extInfo(AccountLogExtBo.builder().enabledFlag(enabledAccountReq.getEnabledFlag()).processInstId(accountBpmResBo.getProcessInstId()).build())
                        .createdBy(enabledAccountReq.getOperator())
                        .build());
        //返回工单号
        return accountBpmResBo.getWorkOrderNo();
    }

    /**
     * 启停用账户BPM工单结果通知
     * @param bpmNoticeInfo 审批结果
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public void dealEnableAccountResult(BpmNoticeInfo bpmNoticeInfo) {
        //校验状态
        if(!TaskStatusEnum.STATUS_APPROVED.name().equals(bpmNoticeInfo.getStatus())
                && !TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            log.warn("审批工单号:{},非终态,status:{}",bpmNoticeInfo.getOrderNo(),bpmNoticeInfo.getStatus());
            return;
        }
        //查询账户
        AccountLogDo accountLogDo = accountLogRepository.getByWorkOrderNo(bpmNoticeInfo.getOrderNo());
        if(accountLogDo == null || !AccountStatus.APPROVING.name().equals(accountLogDo.getStatus())){
            log.warn("审批工单号:{},不存在或状态异常",bpmNoticeInfo.getOrderNo());
            return;
        }
        //审批拒绝
        if(TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder()
                    .workOrderNo(bpmNoticeInfo.getOrderNo())
                    .status(AccountStatus.FAILED.name())
                    .message(AccountStatus.FAILED.getDesc())
                    .build());
            return;
        }
        //审批通过
        accountRepository.updateByAccountId(AccountDo.builder()
                        .accountId(accountLogDo.getAccountId())
                        .accountEnabled(accountLogDo.fetchExtInfo().getEnabledFlag())
                        .build());
        accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder()
                .workOrderNo(bpmNoticeInfo.getOrderNo())
                .status(AccountStatus.SUCCESS.name())
                .message(AccountStatus.SUCCESS.getDesc())
                .build());

    }

    /**
     * 更新开户结果
     * @param accountDo 账户
     * @param applyOpenAccountResponse 开户结果
     * @param accountStatusPayGw 支付网关账户状态
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public void updateOpenAccountResult(AccountDo accountDo, ApplyOpenAccountResponse applyOpenAccountResponse, AccountStatus accountStatusPayGw) {
        AccountDo updAccountDo = AccountDo.builder()
                .accountId(accountDo.getAccountId())
                .accountStatus(accountStatusPayGw)
                .statusDesc(accountStatusPayGw.getDesc())
                .build();
        if (StringUtils.isNotBlank(applyOpenAccountResponse.getThirdPartyMessage())) {
            updAccountDo.setStatusDesc(applyOpenAccountResponse.getThirdPartyMessage());
        }
        if (StringUtils.isNotBlank(applyOpenAccountResponse.getChannelAccountNo())) {
            updAccountDo.setChannelAccountNo(applyOpenAccountResponse.getChannelAccountNo());
        }
        if (StringUtils.isNotBlank(applyOpenAccountResponse.getChannelMemberNo())) {
            updAccountDo.setChannelMemberNo(applyOpenAccountResponse.getChannelMemberNo());
        }
        if (AccountStatus.SUCCESS.equals(accountStatusPayGw)) {
            updAccountDo.setAccountEnabled(Indicator.Y);
        }
        accountRepository.updateByAccountId(updAccountDo);

        if(AccountStatus.SUCCESS.equals(accountStatusPayGw)){
            //成功则插入账户日志记录
            accountLogRepository.insertSelective(AccountLogDo.builder()
                    .accountId(accountDo.getAccountId())
                    .workOrderNo(accountDo.getWorkOrderNo())
                    .operationType(AccountOperationType.OPEN_ACCOUNT)
                    .status(AccountStatus.SUCCESS.name())
                    .message(AccountStatus.SUCCESS.getDesc())
                    .createdBy(accountDo.getCreatedBy())
                    .build());
        }

    }

    /**
     * 分页查询账户日志列表
     * @param req 请求对象
     * @return 响应对象
     */
    @Override
    public QueryAccountLogListResp queryAccountLogList(QueryAccountLogListReq req) {
        PagingResult<AccountLogVo> accountLogPage = accountLogRepository.queryPageList(req);
        return AccountMapping.INSTANCE.convertQueryAccountLogListResp(accountLogPage);
    }

    /**
     * 查询账户交易列表
     *
     * @param req 请求对象
     * @return 响应对象
     */
    @Override
    public List<AccountTransVo> queryAccountTransList(QueryAccountTransListReq req) {

        AccountDo accountDo = accountRepository.getByAccountId(req.getAccountId());
        if(accountDo == null){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        //校验时间范围，不能超过三天
        int daysBetween = DateUtil.daysBetween(req.getStartDate(),req.getEndDate());
        if(daysBetween < 0 || daysBetween > 3){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_DATE_ERROR);
        }

        //查询账户交易
        List<AccountTransVo> accountTransVos = queryChannelTrans(accountDo,req);
        if(CollectionUtils.isEmpty(accountTransVos)){
            return Collections.emptyList();
        }

        //补充账户名称
        accountTransVos.forEach(accountTransVo -> {
            accountTransVo.setAccountName(accountDo.getAccountName());
            accountTransVo.setTransTime(DateUtil.formatDateTime(accountTransVo.getTransTime(),DateUtil.PATTERN,DateUtil.ALL));
        });
        //交易类型过滤
        if(StringUtils.isNotBlank(req.getTransType())){
            return accountTransVos.stream().filter(accountTransVo -> req.getTransType().equals(accountTransVo.getTransType())).collect(Collectors.toList());
        }

        return accountTransVos;
    }

    /**
     * 导出账户交易列表
     *
     * @param req      请求对象
     * @param response 响应对象
     */
    @Override
    public void exportAccountTransExcel(QueryAccountTransListReq req, HttpServletResponse response) throws IOException {
        // 1. 查询数据
        List<AccountTransVo> accountTransVos = queryAccountTransList(req);
        if(CollectionUtils.isEmpty(accountTransVos)){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_WITHDRAW_NOT_EXIST_ERROR);
        }
        Map<String, String> smbpayclTransTypeMap = paymentConfigs.getSmbpayclTransTypeMap();
        accountTransVos.forEach(accountTransVo -> {
            accountTransVo.setTransType(smbpayclTransTypeMap.get(accountTransVo.getTransType()));
        });
        // 2. 转换数据
        List<AccountTransExportBo> dataList = AccountMapping.INSTANCE.convertAccountTransExportBoList(accountTransVos);
        // 3. 写入Excel
        EasyExcel.write(response.getOutputStream(), AccountTransExportBo.class)
                .relativeHeadRowIndex(0)
                .sheet("账户交易明细")
                .doWrite(dataList);
    }

    /**
     * 修改账户
     *
     * @param modifyAccountReq 请求对象
     * @return 响应对象
     */
    @Override
    public String modifyAccount(ModifyAccountReq modifyAccountReq) {
        //校验账户状态
        AccountDo accountDo = accountRepository.getByAccountId(modifyAccountReq.getAccountId());
        if(accountDo == null || !AccountStatus.SUCCESS.equals(accountDo.getAccountStatus())
                || !Indicator.Y.equals(accountDo.getAccountEnabled())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
        }
        //校验账户是否存在流程中工单
        List<AccountLogDo> accountLogDos = accountLogRepository.selectByAccIdAndTypesAndStatus(modifyAccountReq.getAccountId(), Lists.newArrayList(AccountOperationType.EDIT_ACCOUNT), AccountStatus.APPROVING);
        if(CollectionUtils.isNotEmpty(accountLogDos)){
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_ENABLED_ERROR,String.format(ErrorRspCodeEnum.ACCOUNT_ENABLED_ERROR.getMsg(),accountLogDos.get(0).getWorkOrderNo()));
        }
        //查询账户详情
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(modifyAccountReq.getAccountId());

        //修改参数校验
        AccountLogExtBo accountLogExtBo = buildDffParams(accountDo,accountDetailDo,modifyAccountReq);

        //发起修改账户BPM流程
        AccountBpmResBo accountBpmResBo = startModifyBpmFlow(accountDetailDo,accountDo,modifyAccountReq);

        accountLogExtBo.setProcessInstId(accountBpmResBo.getProcessInstId());
        accountLogRepository.insertSelective(AccountLogDo.builder()
                .accountId(accountDo.getAccountId())
                .workOrderNo(accountBpmResBo.getWorkOrderNo())
                .operationType(AccountOperationType.EDIT_ACCOUNT)
                .status(AccountStatus.APPROVING.name())
                .message(AccountStatus.APPROVING.getDesc())
                .extInfo(accountLogExtBo)
                .createdBy(modifyAccountReq.getOperator())
                .build());
        return accountBpmResBo.getWorkOrderNo();
    }

    /**
     * 修改账户审批完成处理
     *
     * @param bpmNoticeInfo 审批结果
     */
    @Override
    public void dealEditAccountResult(BpmNoticeInfo bpmNoticeInfo) {
        //校验状态
        if(!TaskStatusEnum.STATUS_APPROVED.name().equals(bpmNoticeInfo.getStatus())
                && !TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            log.warn("审批工单号:{},非终态,status:{}",bpmNoticeInfo.getOrderNo(),bpmNoticeInfo.getStatus());
            return;
        }
        //查询账户
        AccountLogDo accountLogDo = accountLogRepository.getByWorkOrderNo(bpmNoticeInfo.getOrderNo());
        if(accountLogDo == null || !AccountStatus.APPROVING.name().equals(accountLogDo.getStatus())){
            log.warn("审批工单号:{},不存在或状态异常",bpmNoticeInfo.getOrderNo());
            return;
        }
        //审批拒绝
        if(TaskStatusEnum.STATUS_REJECTED.name().equals(bpmNoticeInfo.getStatus())){
            accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder()
                    .workOrderNo(bpmNoticeInfo.getOrderNo())
                    .status(AccountStatus.FAILED.name())
                    .message(AccountStatus.FAILED.getDesc())
                    .build());
            return;
        }
        //审批通过，启动bizflow开始调用苏商进行更改账户
        UpdateAccountContext updateAccountContext = UpdateAccountContext.builder().accountId(accountLogDo.getAccountId())
                .workOrderNo(accountLogDo.getWorkOrderNo()).bizSerial(IDUtils.genUUID()).build();
        HashMap<String, Object> facts = Maps.newHashMap();
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizSerial(updateAccountContext.getBizSerial())
                .bizKey(BizFlowKeyCode.APPLY_UPDATE_ACCOUNT.getBizKey())
                .facts(facts)
                .build();
        //同步不处理执行结果，等待后续查询
        bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> updateAccountContext).getBizflowResp();
    }

    /**
     * 发起修改账户BPM流程
     * @param accountDetailDo 账户详情
     * @param accountDo 账户
     * @param modifyAccountReq 修改账户请求
     * @return 工单号
     */
    private AccountBpmResBo startModifyBpmFlow(AccountDetailDo accountDetailDo, AccountDo accountDo, ModifyAccountReq modifyAccountReq) {
        BizInfo bizInfo = BizInfo.builder()
                .bizDimension(AccountBPMKeyEnum.MODIFY_ACCOUNT.name())
                .bizOwner(modifyAccountReq.getOperator())
                .bizSerial(accountDo.getAccountId())
                .bizData("")
                .build();


        //业务参数
        Map<String, Object> variables = getModifyVariables(accountDo, accountDetailDo,modifyAccountReq);

        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(AccountBPMKeyEnum.MODIFY_ACCOUNT.getProcessKey())
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(BPMConstant.ACCOUNT_MODIFY)
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        //发起bpm
        SubmitProcessOutput submitProcessOutput = bpmService.synSubmitProcessV2(processInstanceReq, bizInfo);
        if(submitProcessOutput == null || StringUtils.isBlank(submitProcessOutput.getApprovalProcessOrderNo())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_OPEN_BPM_ERROR);
        }
        //返回BPM工单号
        return buildRes(submitProcessOutput.getApprovalProcessOrderNo());
    }

    /**
     * 构建修改账户参数
     * @param accountDo 账户
     * @param accountDetailDo 账户详情
     * @param modifyAccountReq 修改账户请求
     * @return 修改账户参数
     */
    private Map<String, Object> getModifyVariables(AccountDo accountDo, AccountDetailDo accountDetailDo, ModifyAccountReq modifyAccountReq) {
        //账户信息
        Map<String, Object> dataMap = Maps.newHashMap();
        dataMap.put(BPMConstant.ACCOUNT_NO, accountDo.getChannelAccountNo());
        dataMap.put(BPMConstant.CORP_ENTITY, accountDo.getAccountSubject());
        dataMap.put(BPMConstant.REMARK, modifyAccountReq.getRemark());
        //变动信息
        Map<String, Object> updateInfo = Maps.newHashMap();
        //变动项集合
        List<Map<String, Object>> updateParams = Lists.newArrayList();
        //账户名称
        updateParams.add(buildModifyParam(modifyAccountReq.getAccountName(),accountDo.getAccountName(),BPMConstant.ACCOUNT_NAME_CN));
        //绑定对公账户名称
        updateParams.add(buildModifyParam(modifyAccountReq.getCorporateAccountName(),accountDetailDo.getCorporateAccountName(),BPMConstant.CORPORATE_ACCOUNT_NAME_CN));
        //绑定对公账户号
        updateParams.add(buildModifyParam(modifyAccountReq.getCorporateAccountCardNo(),accountDetailDo.getCorporateAccountCardNo(),BPMConstant.CORPORATE_ACCOUNT_CARD_NO_CN));
        //开户行名
        updateParams.add(buildModifyParam(modifyAccountReq.getBankName(),accountDetailDo.getBankName(),BPMConstant.BANK_NAME_CN));
        //开户行号
        updateParams.add(buildModifyParam(modifyAccountReq.getBankBranchCode(),accountDetailDo.getBankBranchCode(),BPMConstant.BANK_BRANCH_CODE_CN));

        updateInfo.put(BPMConstant.CHILDREN, updateParams);

        //返回对象
        Map<String, Object> variables = Maps.newHashMap();
        variables.put(BPMConstant.DATAMAP_PROCESS_INSTANCE_DATA_STRUCTURE, dataMap);
        variables.put(BPMConstant.UPDATE_INFO, Lists.newArrayList(updateInfo));

        return variables;
    }

    /**
     * 构建修改参数
     * @param newValue 新值
     * @param oldValue 旧值
     * @param columnName 列名
     * @return 修改参数
     */
    private Map<String, Object> buildModifyParam(String newValue, String oldValue, String columnName) {
        Map<String, Object> param = Maps.newHashMap();
        param.put(BPMConstant.NEW_VALUE, newValue);
        param.put(BPMConstant.OLD_VALUE, oldValue);
        param.put(BPMConstant.COLUMN_NAME, columnName);
        param.put(BPMConstant.HIGH_LIGHT, !oldValue.equals(newValue));
        return param;
    }


    /**
     * 校验并构建变动项
     * @param accountDo 账户
     * @param accountDetailDo 详情
     * @param modifyAccountReq 请求
     * @return 变动项
     */
    private AccountLogExtBo buildDffParams(AccountDo accountDo, AccountDetailDo accountDetailDo, ModifyAccountReq modifyAccountReq) {
        if(accountDo.getAccountName().equals(modifyAccountReq.getAccountName())
                && accountDetailDo.getCorporateAccountName().equals(modifyAccountReq.getCorporateAccountName())
                && accountDetailDo.getCorporateAccountCardNo().equals(modifyAccountReq.getCorporateAccountCardNo())
                && accountDetailDo.getBankName().equals(modifyAccountReq.getBankName())
                && accountDetailDo.getBankBranchCode().equals(modifyAccountReq.getBankBranchCode())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_CHANGE_INFO_ERROR);
        }
        return AccountMapping.INSTANCE.convertModifyAccountBo(modifyAccountReq);

    }


    /**
     * 查询渠道交易
     * @param accountDo 账户
     * @param req 请求对象
     * @return 交易列表
     */
    private List<AccountTransVo> queryChannelTrans(AccountDo accountDo,QueryAccountTransListReq req) {

        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());

        List<AccountTransVo> respList = Lists.newArrayList();
        int currPage = 1;
        boolean flag = false;
        do {
            // 循环体：需要重复执行的代码
            //发起账户交易查询
            AccountTransRequest accountTransRequest = new AccountTransRequest();
            accountTransRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
            accountTransRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
            accountTransRequest.setMerchantId(bizCodeConfig.getMerchantId());

            accountTransRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
            accountTransRequest.setChannelMemberNo(accountDo.getChannelMemberNo());
            accountTransRequest.setStartDate(DateUtil.dateToString(req.getStartDate(), DateUtil.DATA_FORMAT_YMD));
            accountTransRequest.setEndDate(DateUtil.dateToString(req.getEndDate(), DateUtil.DATA_FORMAT_YMD));
            accountTransRequest.setPageNum(String.valueOf(currPage));
            accountTransRequest.setPageSize(String.valueOf(100));
            AccountTransResponse accountTransResponse = accountManagePayGwClient.queryAccountTrans(accountTransRequest);

            if(!TransResultStatus.SUCCESS.equals(accountTransResponse.getTransResultStatusEnum())){
                throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_BALANCE_QUERY_ERROR, accountTransResponse.getThirdPartyMessage());
            }
            currPage++;
            if(CollectionUtils.isNotEmpty(accountTransResponse.getAccountTransVoList())){
                respList.addAll(accountTransResponse.getAccountTransVoList());
            }
            //
            if(NumberUtil.isNotNullAndPositive(accountTransResponse.getTotalNum()) && NumberUtil.isNotNullAndPositive(accountTransResponse.getPageNum())
                    && NumberUtil.isNotNullAndPositive(accountTransResponse.getPageSize())){
                flag = accountTransResponse.getTotalNum() > (accountTransResponse.getPageNum() * accountTransResponse.getPageSize());
            }
            // 存在下一页 && 当前页面小于指定配置值
        } while (flag && currPage <= paymentConfigs.getQueryAccountTransMaxPage());

        return respList;
    }


    /**
     * 启动bpm流程
     * @param enabledAccountReq 请求对象
     * @param accountDo 账户对象
     * @return 工单号
     */
    private AccountBpmResBo startBpmFlow(EnabledAccountReq enabledAccountReq,AccountDo accountDo) {
        BizInfo bizInfo = BizInfo.builder()
                .bizDimension(AccountBPMKeyEnum.ENABLED_ACCOUNT.name())
                .bizOwner(enabledAccountReq.getOperator())
                .bizSerial(accountDo.getAccountId())
                .bizData("")
                .build();


        String issue = Indicator.Y.equals(enabledAccountReq.getEnabledFlag()) ? BPMConstant.ACCOUNT_ENABLE : BPMConstant.ACCOUNT_DISABLE;

        //业务参数
        Map<String, Object> variables = getVariables(accountDo, issue);

        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(AccountBPMKeyEnum.ENABLED_ACCOUNT.getProcessKey())
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(issue)
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        //发起bpm
        SubmitProcessOutput submitProcessOutput = bpmService.synSubmitProcessV2(processInstanceReq, bizInfo);
        if(submitProcessOutput == null || StringUtils.isBlank(submitProcessOutput.getApprovalProcessOrderNo())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_OPEN_BPM_ERROR);
        }

        return buildRes(submitProcessOutput.getApprovalProcessOrderNo());
    }

    private AccountBpmResBo buildRes(String approvalProcessOrderNo) {
        List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(BpmTransBo.builder().bpmOrderNo(approvalProcessOrderNo).build());
        ProcessInstanceResp processInstanceResp = JSONObject.parseObject(bpmTransBoList.get(0).getBpmResParam(), ProcessInstanceResp.class);
        if(processInstanceResp == null){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_OPEN_BPM_ERROR);
        }
        return AccountBpmResBo.builder().processInstId(processInstanceResp.getId()).workOrderNo(approvalProcessOrderNo).startUid(processInstanceResp.getStartUserId()).build();
    }

    /**
     * 构建变量
     * @param accountDo 账户对象
     * @param issue 工单类型
     * @return 变量
     */
    private Map<String, Object> getVariables(AccountDo accountDo, String issue) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put(BPMConstant.ORDER_TYPE, issue);
        dataMap.put(BPMConstant.ACCOUNT_NAME, accountDo.getAccountName());
        dataMap.put(BPMConstant.ACCOUNT_NO, accountDo.getChannelAccountNo());
        dataMap.put(BPMConstant.ACCOUNT_TYPE, accountDo.getAccountRole().getDesc());
        dataMap.put(BPMConstant.CORP_ENTITY, accountDo.getAccountSubject());
        dataMap.put(BPMConstant.REMARK, accountDo.getRemark());

        Map<String, Object> variables = Maps.newHashMap();
        variables.put(BPMConstant.DATAMAP_PROCESS_INSTANCE_DATA_STRUCTURE,dataMap);
        return variables;
    }

    /**
     * 构建账户余额对象
     * @param accountId 账户id
     * @param accountBalanceResponse 渠道余额对象
     * @return 账户余额对象
     */
    private AccountBalanceInfoDo rebuildAccBalanceDo(String accountId,AccountBalanceResponse accountBalanceResponse,String operator) {
        return AccountBalanceInfoDo.builder()
                .accountId(accountId)
                .accountBalance(accountBalanceResponse.getAccountBalance())
                .availableBalance(accountBalanceResponse.getAvailableAmount())
                .frozenBalance(accountBalanceResponse.getFrozenBalance())
                .onWayBalance(accountBalanceResponse.getOnWayBalance())
                .bankTransactionDate(DateUtil.getNow())
                .balanceUpdateTime(DateUtil.getNow())
                .createdBy(operator)
                .updatedBy(operator)
                .build();
    }

    /**
     * 创建BPM工单
     * @param accountDo 账户对象
     * @return BPM工单号
     */
    private AccountBpmResBo openAccountBPMFlow(AccountDo accountDo) {
        BizInfo bizInfo = BizInfo.builder()
                .bizDimension(AccountBPMKeyEnum.OPEN_ACCOUNT.name())
                .bizOwner(accountDo.getCreatedBy())
                .bizSerial(accountDo.getAccountId())
                .bizData("")
                .build();

        String issue = Indicator.Y.equals(accountDo.getMainAccount()) ? BPMConstant.OPEN_ACCOUNT_FIRST_ISSUE : BPMConstant.OPEN_ACCOUNT_SECOND_ISSUE;

        //业务参数
        Map<String, Object> variables = getVariablesMap(accountDo, issue);

        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(AccountBPMKeyEnum.OPEN_ACCOUNT.getProcessKey())
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(issue)
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();

        SubmitProcessOutput submitProcessOutput = bpmService.synSubmitProcessV2(processInstanceReq, bizInfo);
        if(submitProcessOutput == null || StringUtils.isBlank(submitProcessOutput.getApprovalProcessOrderNo())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_OPEN_BPM_ERROR);
        }

        return buildRes(submitProcessOutput.getApprovalProcessOrderNo());
    }

    /**
     * 构建变量
     * @param accountDo 账户对象
     * @param issue 工单类型
     * @return 变量
     */
    private Map<String, Object> getVariablesMap(AccountDo accountDo, String issue) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put(BPMConstant.ORDER_TYPE, issue);
        dataMap.put(BPMConstant.OPEN_ACCOUNT_TYPE, issue);
        dataMap.put(BPMConstant.ACCOUNT_NAME, accountDo.getAccountName());
        dataMap.put(BPMConstant.ACCOUNT_TYPE, accountDo.getAccountRole().getDesc());
        dataMap.put(BPMConstant.CORP_ENTITY, accountDo.getAccountSubject());
        dataMap.put(BPMConstant.REMARK, accountDo.getRemark());

        Map<String, Object> variables = Maps.newHashMap();
        variables.put(BPMConstant.DATAMAP_PROCESS_INSTANCE_DATA_STRUCTURE,dataMap);
        return variables;
    }



}
