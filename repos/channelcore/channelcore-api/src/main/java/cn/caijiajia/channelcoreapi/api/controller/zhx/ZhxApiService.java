package cn.caijiajia.channelcoreapi.api.controller.zhx;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.*;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.common.file.FileSyncService;
import cn.caijiajia.channelcoreapi.common.file.bean.FileSyncReq;
import cn.caijiajia.channelcoreapi.common.file.bean.SyncFileTypeEnum;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.*;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.convertor.FileMapper;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.domain.lend.SyncLendResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseBo;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.account.AccountAdjustContext;
import cn.caijiajia.channelcoreapi.processor.lend.zhx.ZhxLendApplyContext;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.zhx.ZhxApplyService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <pre>
 * 担保提审接口服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Service
@Slf4j
public class ZhxApiService {

    @Autowired
    private LockService lockService;
    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private FileSyncService fileSyncService;


    @Autowired
    private ZhxApplyService zhxApplyService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ChannelConfigService channelConfigService;


    public ZhxLendApplyResp lendApply(ZhxLendApplyReq zhxLendApplyReq) {
        final String channel = zhxLendApplyReq.getChannel();
        final String applySerial = zhxLendApplyReq.getApplySerial();
        // 并发控制
        return (ZhxLendApplyResp) lockService.lock(applySerial, () -> {
            //  幂等检查
            final ZhxLendApplyResp guaranteeApplyIdempotent= zhxApplyService.checkLendApplyIdempotent(channel, applySerial);
            if (guaranteeApplyIdempotent != null) {
                return guaranteeApplyIdempotent;
            }
            // 构建上下文对象
            ZhxLendApplyContext zhxLendApplyContext = ZhxLendApplyMapping.INSTANCE.convertGuaranteeApplyContext(zhxLendApplyReq);
            ValidateUtil.validate(zhxLendApplyContext);
            // 执行bizFlow
            String bizKeyFlow = channelApiConfigs.getBizFlowKeyMapping().get(Method.GUARANTEE_APPLY.getMethod());
            final BizflowResp<ZhxLendApplyContext> bizFlowResp = bizFlowService.runBizFlowV5(bizKeyFlow, zhxLendApplyContext.getInnerSerial(), zhxLendApplyContext, null);
            if (bizFlowResp == null) {
                return new ZhxLendApplyResp()
                        .setApplySerial(applySerial)
                        .setCreditStatus(ZhxCreditStatus.SUBMIT_FAIL)
                        .setLendStatus(ZhxLendStatus.SUBMIT_FAIL)
                        .setCode(ResponseEnum.SYS_ERROR.getCode())
                        .setMsg(ResponseEnum.SYS_ERROR.getMsg())
                        ;
            }
            return ZhxLendApplyMapping.INSTANCE.convertGuaranteeApplyResponse(zhxLendApplyContext.getCreditApplyBO(), zhxLendApplyContext.getLendSubmitBO());
        });
    }


    public ZhxCreditSyncResp syncAuditResult(ZhxCreditSyncReq zhxCreditSyncReq) {
        final String channel = zhxCreditSyncReq.getChannel();
        final String applySerial = zhxCreditSyncReq.getApplySerial();

        // 并发控制
        return lockService.lock(applySerial, () -> {

            // 1. check请求是否合法，请求是否是终态
            ZhxCreditStatus zhxCreditSyncReqStatus = zhxCreditSyncReq.getStatus();
            ValidateUtil.checkArgument(zhxCreditSyncReqStatus == ZhxCreditStatus.ACCEPTED
                    || zhxCreditSyncReqStatus == ZhxCreditStatus.DENIED, ResponseEnum.PARAM_ERROR, "同步状态有误");
            // 2.检查记录是否存在
            CreditApplyRecord creditApplyRecord = zhxApplyService.findCreditApplyRecord(channel, applySerial);
            LendRecord lendRecordBO = zhxApplyService.findLendApplyRecord(channel, applySerial);
            ValidateUtil.checkArgument(creditApplyRecord != null && lendRecordBO != null, ResponseEnum.LEND_RECORD_NOT_EXIST);
            // 3.校验状态是否是审核中、bizflow状态是paused
            CreditApplyStatus creditStatus = creditApplyRecord.getCreditStatus();
            LendStatus lendStatus = lendRecordBO.getLoanStatus();
            boolean isPaused = bizFlowService.checkPausedStatus(creditApplyRecord.getLawId());
            if (creditStatus == CreditApplyStatus.AUDITING && isPaused && lendStatus == LendStatus.SUBMIT_SUCCESS ) {
                // 修改授信状态
                // 拉起bizflow继续执行
                Map<String, Object> facts = Maps.newHashMap();
                CreditApplyAuditBO creditApplyAuditBO = ZhxLendApplyMapping.INSTANCE.convertCreditApplyAuditBO(zhxCreditSyncReq);
                creditApplyAuditBO.setLawId(creditApplyRecord.getLawId());
                creditApplyAuditBO.setUid(creditApplyRecord.getUid());
                creditApplyAuditBO.setCuid(creditApplyRecord.getCuid());

                facts.put(BizFactConstant.SYNC_CREDIT_RESULT.getCode(), creditApplyAuditBO);
                bizFlowService.callBackBizFlowV2(creditApplyRecord.getLawId(), facts);
            }
            // 组装结果
            return zhxApplyService.getZhxCreditSyncResp(channel, applySerial);
        });
    }

    /**
     * 同步放款状态
     * @param zhxLendApplyReq 放款信息
     * @return 放款结果
     */
    public ZhxLendSyncResp syncLendResult(ZhxLendSyncReq zhxLendApplyReq) {
        final String channel = zhxLendApplyReq.getChannel();
        final String applySerial = zhxLendApplyReq.getApplySerial();

        // 并发控制
        return lockService.lock(applySerial, () -> {

            // 1. check请求是否合法，请求是否是终态
            ZhxLendStatus zhxLendApplyReqStatus = zhxLendApplyReq.getStatus();
            ValidateUtil.checkArgument(zhxLendApplyReqStatus == ZhxLendStatus.SUCCESS
                    || zhxLendApplyReqStatus == ZhxLendStatus.FAILED  || zhxLendApplyReqStatus == ZhxLendStatus.DENIED,  ResponseEnum.PARAM_ERROR, "同步状态有误");

            // 2.检查记录是否存在
            CreditApplyRecord creditApplyRecord = zhxApplyService.findCreditApplyRecord(channel, applySerial);
            LendRecord lendRecordBO = zhxApplyService.findLendApplyRecord(channel, applySerial);
            ValidateUtil.checkArgument(creditApplyRecord != null && lendRecordBO != null, ResponseEnum.LEND_RECORD_NOT_EXIST);

            // 3.授信已经终态、放款提交成功、bizflow状态是paused
            CreditApplyStatus creditStatus = creditApplyRecord.getCreditStatus();
            boolean isCreditFinish = creditStatus == CreditApplyStatus.ACCEPTED || creditStatus == CreditApplyStatus.DENIED;
            LendStatus lendStatus = lendRecordBO.getLoanStatus();
            boolean isPaused = bizFlowService.checkPausedStatus(lendRecordBO.getLendSerial());
            if (isCreditFinish && lendStatus == LendStatus.SUBMIT_SUCCESS && isPaused) {
                // 拉起bizflow继续执行
                Map<String, Object> facts = Maps.newHashMap();
                SyncLendResultBO syncLendResultBO = ZhxLendApplyMapping.INSTANCE.convertSyncLendResultBO(zhxLendApplyReq);
                syncLendResultBO.setLendSerial(lendRecordBO.getLendSerial());
                syncLendResultBO.setUid(creditApplyRecord.getUid());
                syncLendResultBO.setCuid(creditApplyRecord.getCuid());

                facts.put(BizFactConstant.SYNC_LEND_RESULT.getCode(), syncLendResultBO);
                bizFlowService.callBackBizFlowV2(lendRecordBO.getLendSerial(), facts);
            }
            // 组装返回结果
            return zhxApplyService.ZhxLendSyncResp(channel, applySerial);
        });
    }

    /**
     * 同步放款状态
     * @param zhxLendApplyReq 放款信息
     * @return 放款结果
     */
    public BaseResp syncFile(FileSyncReq zhxLendApplyReq) {
        if (StringUtils.isBlank(zhxLendApplyReq.getRequestSerial())) {
            zhxLendApplyReq.setRequestSerial(UUID.randomUUID().toString());
        }
        FileSyncBO fileSyncBO = FileMapper.INSTANCE.map(zhxLendApplyReq);
        // 保存文件请求到数据库
        fileSyncService.saveFile(fileSyncBO);
        if (SyncFileTypeEnum.SNAPSHOT == fileSyncBO.getFileType()) {
            // 同步文件
            fileSyncService.handleSyncFile(fileSyncBO);
        }

        return new BaseResp()
                .setCode(ResponseEnum.SUCCESS.getCode())
                .setMsg(ResponseEnum.SUCCESS.getMsg());
    }

    public BaseResp supplement(ZhxSupplementApplyReq zhxSupplementApplyReq) {

        // 并发控制
        return lockService.lock(zhxSupplementApplyReq.getUid(), () -> {
            // 校验用户是否存在
            // 检查uid是否已存在映射
            final UserMapping userMappingByChannelAndUid = userRepository.findByChannelAndUid(zhxSupplementApplyReq.getChannel(), zhxSupplementApplyReq.getUid());
            if (userMappingByChannelAndUid == null) {
                throw new ApiBizException(ResponseEnum.USER_MAPPING_ERROR, "用户不存在");
            }
            CreditSupplementInfoBo creditSupplementInfoBo = ZhxLendApplyMapping.INSTANCE.convertZhxSupplementApplyReq(zhxSupplementApplyReq);
            // 开始补件
            zhxApplyService.supplement(creditSupplementInfoBo);
            return new BaseResp()
                    .setCode(ResponseEnum.SUCCESS.getCode())
                    .setMsg(ResponseEnum.SUCCESS.getMsg());
        });
    }

    /**
     * 关闭注册
     * @param userCloseRegisterReq 业务上下文
     * @return response
     */
    public UserCloseRegisterResponse closeRegister(UserCloseRegisterReq userCloseRegisterReq) {
        // 校验用户是否存在
        UserMapping userInfo = userRepository.findByChannelAndUid(userCloseRegisterReq.getChannel(), userCloseRegisterReq.getUid());
        ValidateUtil.checkArgument(userInfo != null, ResponseEnum.USER_NOT_EXIST);
        UserCloseBo userCloseBo = ZhxLendApplyMapping.INSTANCE.convertUserCloseIBo(userCloseRegisterReq);
        userCloseBo.setCuid(userInfo.getCuid());
        userService.checkAndCloseUser(userCloseBo);
        return ZhxLendApplyMapping.INSTANCE.convertUserCloseRegisterResponse(userCloseBo);
    }

    /**
     * 账户调整申请
     *
     * @param accountAdjustList 账户调账业务对象
     * @return AccountAdjustBO
     */
    public List<AccountAdjustBO> accountAdjustApply(List<AccountAdjustBO> accountAdjustList) {
        ValidateUtil.checkArgument(accountAdjustList != null && !accountAdjustList.isEmpty(), ResponseEnum.PARAM_ERROR, "账户调账业务对象不能为空");

        final String bizSerial = accountAdjustList.get(0).getBizSerial();
        // 并发控制
        return lockService.lock(String.format(LockKey.GUARANTEE_ACCOUNT_ADJUST_LOCK_KEY, bizSerial), () -> {
            for (AccountAdjustBO accountAdjustBO : accountAdjustList) {
                // 调额调价回调地址未配置兼容
                final CreditConfig creditConfig = channelConfigService.getCreditConfig(accountAdjustBO.getChannel());
                final String creditLimitChangeNotifyUrl = creditConfig.getQuotaAndFeeChangeNotify();
                if (StringUtils.isBlank(creditLimitChangeNotifyUrl)) {
                    log.warn("调额调价回调地址未配置,忽略");
                    accountAdjustBO.setCode(ResponseEnum.SUCCESS);
                    accountAdjustBO.setMsg(ResponseEnum.SUCCESS.getMsg());
                    continue;
                }

                // 基础参数校验
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accountAdjustBO.getChannel()), ResponseEnum.PARAM_ERROR, "渠道不能为空");
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accountAdjustBO.getUid()), ResponseEnum.PARAM_ERROR, "uid不能为空");
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accountAdjustBO.getBizSerial()), ResponseEnum.PARAM_ERROR, "业务流水号不能为空");
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accountAdjustBO.getAdjustSerial()), ResponseEnum.PARAM_ERROR, "调整流水号不能为空");
                final RiskAccountOperationEnum operation = accountAdjustBO.getOperation();
                if (RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE.equals(operation)) {
                    ValidateUtil.checkArgument(accountAdjustBO.getCreditLimit() != null, ResponseEnum.PARAM_ERROR, "授信额度不能为空");
                } else if (RiskAccountOperationEnum.PRICING_CHANGE.equals(operation)) {
                    ValidateUtil.checkArgument(accountAdjustBO.getAnnualFeeRate() != null, ResponseEnum.PARAM_ERROR, "年费费率不能为空");
                } else {
                    log.warn("未知的账户调整类型, 忽略");
                    continue;
                }

                // 构建业务流上下文对象
                AccountAdjustContext accountAdjustContext = AccountAdjustContext.builder()
                        .channel(accountAdjustBO.getChannel())
                        .accountAdjustSerial(accountAdjustBO.getBizSerial())
                        .operation(accountAdjustBO.getOperation())
                        .uid(accountAdjustBO.getUid())
                        .accountAdjustBO(accountAdjustBO)
                        .build();
                // 执行bizFlow
                String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(Method.GUARANTEE_ACCOUNT_ADJUST_NOTIFY.getMethod());
                final BizflowResp<AccountAdjustContext> bizFlowResp = bizFlowService.runBizFlowV5(bizKeyFlow, accountAdjustBO.getAdjustSerial(), accountAdjustContext, null);
                if (bizFlowResp == null) {
                    accountAdjustBO.setAdjustStatus(AccountAdjustStatus.FAILED);
                    accountAdjustBO.setCode(ResponseEnum.SYS_ERROR);
                    accountAdjustBO.setMsg(ResponseEnum.SYS_ERROR.getMsg());
                }
            }
            return accountAdjustList;
        });
    }

}
