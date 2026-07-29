package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditSuccessHandler;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * @author zengxiaojie
 * 重资产无授信放款参数设置
 */
@Slf4j
@Service
public class FundStandardNoCreditLendParamSettingProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    public static final String NO_NEED_CREDIT = "noNeedCredit";

    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CreditSuccessHandler creditSuccessHandler;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> facts = processContext.getFacts();
        //资方是否不需要授信
        if (isNoNeedCredit(lendForm.getBank())) {
            // 资方无需授信，直接将授信状态改为成功即可
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            Optional.ofNullable(creditInfo).ifPresent(credit -> {
                CreditInfoWithBLOBs updateCredit = new CreditInfoWithBLOBs();
                updateCredit.setId(credit.getId());
                updateCredit.setCreditStatus(CreditStatusEnum.SUCCESS.name());

                // 设置授信申请时间
                JSONObject creditParams = Optional.ofNullable(credit.getRequestInfo()).map(JSONObject::parseObject).orElseGet(JSONObject::new);
                creditParams.put("applyDate", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
                updateCredit.setRequestInfo(JSONObject.toJSONString(creditParams));


                creditInfoService.updateByPrimaryKeySelective(updateCredit);

                try {
                    creditSuccessHandler.insertCreditInfoSnapshot(creditInfo, lendTransBo.getAssetId());
                } catch (Exception e) {
                    log.warn("更新授信信息快照失败", e);
                }

            });
            facts.put(DecisionInputConstant.NEED_CREDIT_APPLY, YesNoEnum.NO.name());
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private boolean isNoNeedCredit(String bank) {
        return configs.getBankAssetidList().containsKey(NO_NEED_CREDIT) && configs.getBankAssetidList().get(NO_NEED_CREDIT).contains(bank);
    }
}
