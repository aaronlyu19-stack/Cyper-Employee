package cn.caijiajia.channelcoreapi.integration.applycenter.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.tradengine.apply.common.bo.ImgStoreInfoBo;
import cn.caijiajia.tradengine.apply.common.constant.ApplyBizSceneEnum;
import cn.caijiajia.tradengine.apply.common.constant.AuditResultEnum;
import cn.caijiajia.tradengine.apply.common.constant.SupplementSceneEnum;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.req.AuditSyncReq;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResultResp;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * <pre>
 * 调用ApplyCenter应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class ZhxApplyCenterDelegator extends BaseZhxDelegator implements IApplyCenterDelegator {
    @Autowired
    private TradengineApplyFeignClient tradengineApplyFeignClient;

    @Override
    public CreditApplySubmitBO channelApply(CreditApplyBO creditApplyBO) {
        ApplyReq applyReq = ZhxLendApplyMapping.INSTANCE.toCreditApplyReq(creditApplyBO);
        applyReq.setApplyScene(ApplyBizSceneEnum.APPLY.name());
        applyReq.setApplyTemplate(creditApplyBO.getChannel() + "_" + ApplyBizSceneEnum.APPLY.name());
        ApplyResp applyResp = tradengineApplyFeignClient.chanelApply(applyReq);
        return ZhxLendApplyMapping.INSTANCE.convertCreditApplySubmitBO(applyResp);
    }

    @Override
    public void supplementInfoV1(LendSubmitBO customerReq) {

    }

    @Override
    public void sceneSupplyment(LendSubmitBO lendSubmitBO) {
        super.apply(() -> {
            ParameterThreadLocal.setRequestChannel(lendSubmitBO.getChannel());
            ParameterThreadLocal.setUid(lendSubmitBO.getUid());
            CustomerSupplementReq customerSupplementReq = ZhxLendApplyMapping.INSTANCE.convertToCustomerSupplementReq(lendSubmitBO);
            tradengineApplyFeignClient.customerSupplement(customerSupplementReq);
        });
    }

    @Override
    public void sceneSupplyment(CreditSupplementInfoBo supplementInfoBo) {
        super.apply(() -> {
            ParameterThreadLocal.setRequestChannel(supplementInfoBo.getChannel());
            ParameterThreadLocal.setUid(supplementInfoBo.getUid());
            CustomerSupplementReq customerSupplementReq = ZhxLendApplyMapping.INSTANCE.convertCustomerSupplementReq(supplementInfoBo);
            tradengineApplyFeignClient.customerSupplement(customerSupplementReq);
        });
    }

    @Override
    public void supplementInformation(CreditApplyBO creditApplyBO, ImageDataBO imageDataBO, String supplier) {
        super.apply(() -> {
            ParameterThreadLocal.setRequestChannel(creditApplyBO.getChannel());
            ParameterThreadLocal.setUid(creditApplyBO.getUid());
            final CustomerSupplementReq customerSupplementReq = CreditApplyMapping.INSTANCE.convertCustomerSupplementReq(creditApplyBO, imageDataBO, supplier);
            tradengineApplyFeignClient.customerSupplement(customerSupplementReq);
        });
    }

    @Override
    public CreditApplyAuditBO getApplySubmitRecord(String uid, String lawId) {
        return super.apply(() -> {
            final ApplyResultResp applyResultResp = tradengineApplyFeignClient.getApplyResult(uid, lawId);
            applyResultResp.setStatus(Optional.ofNullable(applyResultResp.getStatus()).orElse(AuditResultEnum.AUDITING));
            // 当提交进件失败 查询状态需要转换
            if (applyResultResp.getStatus() == AuditResultEnum.NOT_FUND) {
                applyResultResp.setStatus(AuditResultEnum.DENIED);
            }
            String auditEnm = AuditResultEnum.isFinalStatus(applyResultResp.getStatus().name()) ?
                    applyResultResp.getStatus().name() : AuditResultEnum.AUDITING.name();
            return new CreditApplyAuditBO()
                    .setUid(applyResultResp.getUid())
                    .setLawId(applyResultResp.getLawId())
                    .setErrorCode(applyResultResp.getErrorCode())
                    .setReason(applyResultResp.getReturnMessage())
                    .setResult(CreditAuditStatus.valueOf(auditEnm));
        });
    }

    @Override
    public CreditApplyAuditBO syncAuditResult(CreditApplyAuditBO creditApplyAuditBO) {
        AuditSyncReq auditSyncReq = ZhxLendApplyMapping.INSTANCE.toAuditSyncReq(creditApplyAuditBO);
        AccountSyncResp accountSyncResp = tradengineApplyFeignClient.syncAuditResult(auditSyncReq);
        return ZhxLendApplyMapping.INSTANCE.toAuditSyncResp(accountSyncResp);

    }

    @Override
    protected String callError() {
        return CallError.CALL_APPLY_CENTER_ERROR.getMsg();
    }

}
