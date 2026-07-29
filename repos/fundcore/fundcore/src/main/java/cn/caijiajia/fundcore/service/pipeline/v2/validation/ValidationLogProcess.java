package cn.caijiajia.fundcore.service.pipeline.v2.validation;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.ValidationLogEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 落库还款表信息
 *
 * @Author wangjingyuan
 * @Date 2019-06-24 16:17
 * @Version 1.0
 **/
@Slf4j
@Service
public class ValidationLogProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            ValidationLog validationLog = new ValidationLog();
            validationLog.setOrderNo(lendForm.getStageOrderNo());
            validationLog.setUid(lendForm.getUid());
            validationLog.setName(lendForm.getCustName());
            validationLog.setMobile(lendForm.getTelNo());
            validationLog.setCertificateType(lendForm.getIdType());
            validationLog.setCertificateNo(lendForm.getIdNo());
            validationLog.setCardType(CardType.DEBIT.name());
            validationLog.setCardNo(lendForm.getDebitCardNo());
            validationLog.setStatus(ValidationLogEnum.SUCCESS.name());
            validationLog.setCreatedAt(new Date());
            validationLog.setUpdatedAt(new Date());
            validationLog.setFund(lendTransBo.getBank());
            validationLogService.insertSelective(validationLog);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("记录还款卡信息失败", e);
            return createPausedProcessResult("记录还款卡信息失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
