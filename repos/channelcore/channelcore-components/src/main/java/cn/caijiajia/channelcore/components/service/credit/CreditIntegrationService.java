package cn.caijiajia.channelcore.components.service.credit;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.QueryCreditResponseBo;
import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.user.UserIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.constants.enums.SceneEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.hutool.core.util.EnumUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author: Xia Yu
 * @Description: 授信通用服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
@Slf4j
public class CreditIntegrationService {


    @Autowired
    private CreditConverter creditConverter;

    @Autowired
    private TradeEngineProxy tradeEngineProxy;

    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;

    @Autowired
    private CreditDbService creditStoreService;

    @Autowired
    private CreditFileService creditFileService;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Resource
    private ConfigIntegrationService configIntegrationService;


    @Autowired
    private UserIntegrationService userIntegrationService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private LendDbService lendDbService;

    /**
     * 同步授信申请
     * @param creditApplyInfoBo creditApplyInfoBo
     * @return CreditApplyInfoBo
     */
    @Transactional(transactionManager = "transactionManager")
    public CreditApplyInfoBo getCreditApplyInfoBo(CreditApplyInfoBo creditApplyInfoBo) {
        SyncAuditResultBO syncAuditResultBO = creditApplyInfoBo.getSyncAuditResultBO();
        // 1. check请求是否合法，请求是否是终态
        boolean isFinalStatus = SubmitStatusEnum.isAuditingFinalStatus(syncAuditResultBO.getCreditStatus());
        Checker.checkTrueThrowSeverException(isFinalStatus, ChannelBusinessErrorEnum.CREDIT_SYNC_NOT_FINAL_STATUS);
        // 2.检查记录是否存在
        UserApplyLog userApplyLog = creditStoreService.findUserApplyLog(syncAuditResultBO.getChannel(), syncAuditResultBO.getApplyNo());
        Checker.checkTrueThrowSeverException(userApplyLog != null, ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        // 校验bizflow是否paused状态
        boolean isPaused = bizFlowCommonExeService.checkPausedStatus(userApplyLog.getLawId());
        if (isPaused) {
            // 3.校验状态是否是审核中
            SubmitStatusEnum submitStatusEnum = EnumUtil.fromString(SubmitStatusEnum.class, userApplyLog.getStatus());
            boolean canAudit = !SubmitStatusEnum.beforeAuditingStatus().contains(submitStatusEnum);
            Checker.checkTrueThrowSeverException(canAudit, ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
            if (submitStatusEnum == SubmitStatusEnum.AUDITING) {
                // 修改授信状态
                creditStoreService.updateApplyLogStatus(syncAuditResultBO.getApplyNo(), syncAuditResultBO.getChannel(), submitStatusEnum, syncAuditResultBO.getCreditStatus(), syncAuditResultBO.getRejectMsg(), syncAuditResultBO.getRejectCode());
                // 拉起bizflow继续执行
                Map<String, Object> facts = Maps.newHashMap();
                facts.put(BizFact.SYNC_RESULT_REQUEST.getCode(), syncAuditResultBO);
                BizflowResp bizflowResp = bizFlowCommonExeService.callBackBizFlowV2(userApplyLog.getLawId(), facts);
                if (bizflowResp == null || BizFlowStatus.ERROR.equals(bizflowResp.getResult())) {
                    creditStoreService.updateApplyLogStatus(syncAuditResultBO.getApplyNo(), syncAuditResultBO.getChannel(),  syncAuditResultBO.getCreditStatus(), SubmitStatusEnum.AUDITING, ChannelBusinessErrorEnum.CREDIT_HANDLER_CREDIT_APPLY_ERROR.getMsg(), ChannelBusinessErrorEnum.CREDIT_HANDLER_CREDIT_APPLY_ERROR.getCode());
                }
            }
        }
        // 组装结果
        QueryCreditResponseBo creditResponseBo = creditConverter.convertQueryCreditResponseBo(creditApplyInfoBo);
        QueryCreditResponseBo queryCreditResponseBo = queryCreditResponse(creditResponseBo);
        creditApplyInfoBo.setQueryCreditResponseBo(queryCreditResponseBo);
        return creditApplyInfoBo;
    }

    /**
     * 授信结果查询
     *
     * @param queryCreditResponseBo 查询授信结果
     * @return 返回结果
     */
    public QueryCreditResponseBo queryCreditResponse(QueryCreditResponseBo queryCreditResponseBo) {
        // 获取用户申请记录
        UserApplyLog busUserApplyLog = creditStoreService.queryUserApplyLogByApplyNo(queryCreditResponseBo.getChannel(), queryCreditResponseBo.getApplyNo());
        // 转换结果
        return creditConverter.convertQueryCreditResponse(queryCreditResponseBo, busUserApplyLog);
    }

    public AccountAdjustBO accountAdjustApply(AccountAdjustBO accountAdjustBO) {
        accountAdjustBO.setUid(accountAdjustBO.getUid());
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(accountAdjustBO.getChannel());
        accountAdjustBO.setChannelConfigBo(channelConfigBo);
        // 校验用户状态
        userIntegrationService.checkUserStatus(accountAdjustBO.getUid());
        // 获取协议
        // 获取下载的文件
        enhanceContractInfoList(accountAdjustBO);
        tradeEngineProxy.accountAdjustApply(accountAdjustBO);
        return accountAdjustBO;
    }

    private void enhanceContractInfoList(AccountAdjustBO accountAdjustBO) {
        List<FileInfoBo> fileList = fileIntegrationService.getContractInfoList(accountAdjustBO.getChannel(), accountAdjustBO.getContractSnapshots());
        // 文件转存
        fileIntegrationService.sftpToOss(accountAdjustBO.getChannel(), accountAdjustBO.getUid(), accountAdjustBO.getOpenId(), accountAdjustBO.getApplyNo(), fileList, accountAdjustBO.getChannelConfigBo());
        accountAdjustBO.setFileInfoBoList(fileList);
    }

    /**
     * 补充授信
     * @param creditSupplementInfoBo 补充授信信息
     * @return bo
     */
    public CreditSupplementInfoBo supplement(CreditSupplementInfoBo creditSupplementInfoBo) {
        // 加载配置
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(creditSupplementInfoBo.getChannel());
        UserInfo userInfo = userRepo.findOneByUid(creditSupplementInfoBo.getChannel(), creditSupplementInfoBo.getUid());
        Checker.checkTrueThrowSeverException(userInfo != null, ChannelBusinessErrorEnum.USER_NOT_EXIST);
        // 获取下载的文件
        creditFileService.enhanceFileList(creditSupplementInfoBo, channelConfigBo);
        // 变更用户手机号
        userIntegrationService.changeRegisterInfo(creditSupplementInfoBo);
        // 提交补充
        tradeEngineProxy.supplement(creditSupplementInfoBo);
        return creditSupplementInfoBo;
    }

    /**
     * 获取补充授信文件
     * @param fileSyncBO fileSyncBO
     */
    public void enhanceFileSyncBO(FileSyncBO fileSyncBO) {
        UserInfo userInfo = userRepo.findOneByOpenIdChannel(Constants.HB_ROUTENAME, fileSyncBO.getOpenId());
        Checker.checkTrueThrowSeverException(userInfo != null, ChannelBusinessErrorEnum.USER_NOT_EXIST);
        fileSyncBO.setUid(userInfo.getUid());
        fileSyncBO.setLawId(fileSyncBO.getBizSerialNo());
        if (SceneEnum.CREDIT_SCENE.contains(fileSyncBO.getScene()) ) {
            UserApplyLog userApplyLog = creditStoreService.findUserApplyLog(fileSyncBO.getChannel(), fileSyncBO.getBizSerialNo());
            Checker.checkTrueThrowSeverException(userApplyLog != null, ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            fileSyncBO.setLawId(userApplyLog.getLawId());
        }
        if (SceneEnum.LEND_SCENE.contains(fileSyncBO.getScene())) {
            LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(fileSyncBO.getBizSerialNo(), fileSyncBO.getChannel());
            Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
            fileSyncBO.setLawId(lendOrder.getOrderNo());
        }
    }
}
