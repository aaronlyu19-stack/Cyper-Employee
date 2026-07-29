package cn.caijiajia.fundcore.service.focusloan.creditscene;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.focusloan.AbstractFocusLoanService;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanSynSubmitCreditService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 贷前提审流程
 *
 * @author 黄士民
 * @date 2024/8/29 17:23
 */
@Service
public class FocusLoanFrontService extends AbstractFocusLoanService {

    @Autowired
    private FocusLoanSynSubmitCreditService synSubmitCreditService;
    @Override
    public CreditScene getCreditScene() {
        return CreditScene.LOAN_FRONT;
    }

    /**
     * 先获取小贷uid
     * 根据流水号查询，不存在走授信流程
     * <p>
     * 数据存在，按照数据返回即可
     *
     * @param creditForm 请求参数
     * @return 响应结果
     */
    @Override
    public CreditResp handlerCredit(CreditForm creditForm) {
        CreditResp creditResp = queryFocusLoanXdUid(creditForm, null);

        CreditPortraitWithBLOBs creditPortrait = queryCreditPortrait(creditForm.getBizSerial());
        if (creditPortrait == null && StringUtils.isNotBlank(creditResp.getFundCreditNo())) {
            LendTransBo lendTransBo = buildlendTransBo(creditForm);
            createCreditPortrait(lendTransBo, creditResp.getFundCreditNo());
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
            Map<String, Object> facts = buildFacts(creditForm, true);
            createBizFlow(lendTransBo, facts);
        }

        return creditResp;

    }

    @Override
    public CreditResp handlerSynCredit(CreditForm creditForm) {
        return synSubmitCreditService.loanFrontSynSubmitCredit(creditForm);
    }

    /**
     * 贷前查询提审信息，直接返回即可
     *
     * @param creditQueryReq 请求参数
     * @return
     */
    @Override
    public CreditResp queryCredit(CreditQueryReq creditQueryReq) {
        CreditPortraitWithBLOBs creditPortrait = queryCreditPortrait(creditQueryReq.getBizSerial());
        return buildResultResp(creditPortrait);
    }


}
