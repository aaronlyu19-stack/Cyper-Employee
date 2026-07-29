package cn.caijiajia.channelcore.components.api;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.common.LockUtil;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.service.credit.CreditCheckService;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 授信组件服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
@Service
public class CreditApiService {

    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;

    @Autowired
    private CreditCheckService creditCheckService;

    @Autowired
    private CreditIntegrationService creditIntegrationService;


    /**
     * 授信申请
     *
     * @param creditApplyInfoBo 授信申请对象
     * @return 授信申请响应对象
     */
    public CreditApplyInfoBo apply(CreditApplyInfoBo creditApplyInfoBo) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.APPLY, creditApplyInfoBo.getOpenId());
        return LockUtil.lock(lockKey, () -> handleApplySubmit(creditApplyInfoBo));
    }

    private CreditApplyInfoBo handleApplySubmit(CreditApplyInfoBo creditApplyInfoBo) {
        // 业务校验（幂等）
        creditCheckService.checkApply(creditApplyInfoBo);
        // 执行业务流程处理，申请处理
        BizflowResp<CreditContext> bizContextBizflowResp = runBizFlow(creditApplyInfoBo);
        // 结果处理（对象的转换、异常的转换、统一的code）
        return handleBizFlowRes(bizContextBizflowResp);
    }


    private CreditApplyInfoBo handleBizFlowRes(BizflowResp<CreditContext> bizflowResp) {
        Checker.checkTrueThrowSeverException(BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || BizFlowStatus.PAUSED.equals(bizflowResp.getResult()),
                ChannelBusinessErrorEnum.SERVICE_ERROR, "bizflow提交失败：" + bizflowResp.getMessage());
        return bizflowResp.getRequestParam().getCreditApplyInfoBo();

    }


    private BizflowResp<CreditContext> runBizFlow(CreditApplyInfoBo creditApplyInfoBo) {
        CreditContext creditContext = new CreditContext();
        creditContext.setOpenId(creditApplyInfoBo.getOpenId());
        creditContext.setChannel(creditApplyInfoBo.getChannel());
        creditContext.setApplyNo(creditApplyInfoBo.getApplyNo());
        creditContext.setCreditApplyInfoBo(creditApplyInfoBo);
        return bizFlowCommonExeService.runBizFlowV5(BizSceneEnum.APPLY, creditApplyInfoBo.getLawId(), creditContext, null);

    }

    /**
     * 授信结果同步
     *
     * @param creditApplyInfoBo 同步结果
     * @return 返回
     */
    public CreditApplyInfoBo syncAuditResult(CreditApplyInfoBo creditApplyInfoBo) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.APPLY_AUDIT_RESULT_SYNC, creditApplyInfoBo.getApplyNo());
        return LockUtil.lock(lockKey, () -> creditIntegrationService.getCreditApplyInfoBo(creditApplyInfoBo));

    }

    /**
     * 账户调整申请
     *
     * @param accountAdjustBO 额度调整申请请求对象
     * @return AccountAdjustBO
     */
    public AccountAdjustBO accountAdjustApply(AccountAdjustBO accountAdjustBO) {
        return creditIntegrationService.accountAdjustApply(accountAdjustBO);
    }

    /**
     * 进件补充申请
     *
     * @param bizBo 补充申请对象
     * @return CreditSupplementInfoBo
     */
    public CreditSupplementInfoBo supplement(CreditSupplementInfoBo bizBo) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.SUPPLEMENT, bizBo.getBizSerial());
        return LockUtil.lock(lockKey, () -> creditIntegrationService.supplement(bizBo));
    }
}
