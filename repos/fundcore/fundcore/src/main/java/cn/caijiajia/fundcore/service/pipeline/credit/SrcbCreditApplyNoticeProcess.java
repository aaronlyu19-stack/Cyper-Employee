package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditApplyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * SRCB授信通知process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:18
 * @Version 1.0
 **/
@Slf4j
@Component
public class SrcbCreditApplyNoticeProcess extends AutoNameProcess<LendTransBo> {

    private static final String FAIL_CODE = "01";


    @Autowired
    private CommonCreditApplyService commonCreditApplyService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private CreditPortraitService creditPortraitService;

    /**
     * 授信申请结果查询
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        if (commonService.isDarkness(lendForm.getBank())) {
            return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
        }

        try {
            String uid = lendForm.getUid();
            CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
            String creditStatus="00";
            if(creditPortrait!=null){
                if(StringUtils.isNotEmpty(creditPortrait.getHbAuditStatus())&&creditPortrait.getHbAuditStatus().equals("DENIED")){
                    creditStatus="01";
                }
            }

            if(lendTransBo.getDataJson()!=null){
                lendTransBo.getDataJson().put("creditStatus",creditStatus);
            }else{
                JSONObject dataJson=new JSONObject();
                dataJson.put("creditStatus",creditStatus);
                lendTransBo.setDataJson(dataJson);
            }

            CreditApplyResult creditApplyResult = commonCreditApplyService.applyCreditNotice(lendTransBo);
            if (creditApplyResult == null || (StatusEnum.FAIL.equals(creditApplyResult.getStatus()) && !FAIL_CODE.equals(creditApplyResult.getRetCode()))) {
                return createPausedProcessResult("SRCB授信通知失败");
            }

            // 将授信结果存储到上下文中
            CreditApplyResult applyResult = lendTransBo.getLendProcess().getCreditResult();
            if (applyResult != null && !applyResult.getStatus().equals(StatusEnum.SUCCESS)) {
                creditApplyResult.setRetMsg(applyResult.getRetMsg());
            }

            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS,
                    creditApplyResult.getStatus() == StatusEnum.SUCCESS ? StatusEnum.SUCCESS : StatusEnum.FAIL);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("授信通知失败，等待再次通知", e);
            return createPausedProcessResult("SRCB授信通知异常");
        }
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
