package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditApplyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.raisecredit.feignclient.RaisecreditFeignclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2020-02-11.
 */
@Slf4j
@Component
public class CreditResultNotifyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private RaisecreditFeignclient raisecreditFeignclient;
    @Autowired
    private CommonService commonService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private CommonCreditApplyService commonCreditApplyService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bank = lendForm.getBank();

        if (commonService.isDarkness(lendForm.getBank())) {
            return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
        }

        AuditStatus hbAuditStatus;
        //人行过来额，订单号为空
        if (StringUtils.isBlank(lendForm.getStageOrderNo())) {
            //查询风控人行审批结果
            AuditStatusResp auditStatusResp = raisecreditFeignclient.selectAuditStatus(uid);
            if (auditStatusResp == null) {
                log.warn("auditStatusResp = null, bank = {}, uid = {}", bank, uid);
                return createPausedProcessResult("未查询到结果，稍后再试");
            }

            hbAuditStatus = auditStatusResp.getAuditStatus();
            if (!AuditStatus.ACCEPTED.equals(hbAuditStatus)
                    && !AuditStatus.DENIED.equals(hbAuditStatus)) {
                return createPausedProcessResult("等待风控人行结果");
            }
        } else {
            hbAuditStatus = AuditStatus.ACCEPTED;
        }

        lendTransBo.getDataJson().put("riskCreditStatus", hbAuditStatus.name());
        //TODO 暂时全部默认成功
        lendTransBo.getDataJson().put("riskCreditStatus", AuditStatus.ACCEPTED.name());
        CreditApplyResult creditApplyResult = commonCreditApplyService.applyCreditNotice(lendTransBo);
        if (creditApplyResult != null && StatusEnum.SUCCESS.equals(creditApplyResult.getStatus())) {
            return createSuccessProcessResult();
        }

        return createPausedProcessResult("人行结果未通知成功");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
