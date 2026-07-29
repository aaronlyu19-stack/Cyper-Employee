package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

@Slf4j
@Service
public class PortraitPreProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();

        try {
            String bankSupport = lendForm.getBank();
            // 获取序列号
            String portraitApplyNo = sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT_PORTRAIT);
            if(bankSupport.equals(BankEnum.ZYBANK.name())){
                portraitApplyNo=lendTransBo.getLendProcess().getCreditApplyNo();
                lendTransBo.getLendForm().setAssetId(BankEnum.ZYBANK.name());
            }
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT_PORTRAIT);

            lendTransBo.getDataJson().put(PORTRAIT_APPLY_NO, portraitApplyNo);

            updatePortraitApplyNo(lendTransBo.getUid(),portraitApplyNo);

            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn("人行征信PROCESS异常,{}",lendTransBo,e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }

    }

    /**
     * 存储流水号
     * @param uid
     * @param portraitApplyNo
     */
    private void updatePortraitApplyNo(String uid, String portraitApplyNo) {

        CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
        creditPortraitWithBLOBs.setApplyNo(portraitApplyNo);
        creditPortraitService.updateSelectPortrait(uid,creditPortraitWithBLOBs);

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
