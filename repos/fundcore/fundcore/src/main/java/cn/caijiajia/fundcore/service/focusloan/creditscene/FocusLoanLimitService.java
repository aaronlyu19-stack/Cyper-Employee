package cn.caijiajia.fundcore.service.focusloan.creditscene;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.focusloan.AbstractFocusLoanService;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanSynSubmitCreditService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 分众小贷调额场景
 *
 * @author 黄士民
 * @date 2024/8/29 17:23
 */
@Service
public class FocusLoanLimitService extends AbstractFocusLoanService {


    @Autowired
    private FocusLoanSynSubmitCreditService synSubmitCreditService;
    @Override
    public CreditScene getCreditScene() {
        return CreditScene.ADJUST_LIMIT;
    }

    /**
     * 提额的流程是
     * 资金需要判断是否有额度，有额度需要调用小贷创建调额场景的授信
     * <p>
     * 无额度走授信场景的授信
     * <p>
     * 场景是否要存储，具体看产品需求
     *
     * @param creditForm 请求参数
     * @return
     */
    @Override
    public CreditResp handlerCredit(CreditForm creditForm) {
        LendTransBo lendTransBo = buildlendTransBo(creditForm);
        // 调额默认查cash户
        String bizType = BusinessTypeEnum.CASH.name();
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        // 判断授信记录是否存在
        CreditInfo creditInfo = queryCreditInfo(lendTransBo, bizType);

        CreditResp creditResp = queryFocusLoanXdUid(creditForm, creditInfo);

        if (StringUtils.isBlank(creditResp.getFundCreditNo())) {
            return creditResp;
        }

        // 调额场景，走授信或不走都需要创建记录
        createCreditPortrait(lendTransBo, creditResp.getFundCreditNo());
        lendTransBo.getLendForm().setBizType(bizType);

        String assetId = standardGrayChecker.queryAssetIdByValue(creditForm.getChannel(), bizType);
        lendTransBo.getLendForm().setAssetId(assetId);


        Map<String, Object> facts = buildFacts(creditForm, creditInfo == null);
        // 创建业务流
        createBizFlow(lendTransBo, facts);

        return creditResp;
    }

    @Override
    public CreditResp handlerSynCredit(CreditForm creditForm) {
        return synSubmitCreditService.adjustLimitSynSubmitCredit(creditForm);
    }


    /**
     * 额度查资信场景，直接返回即可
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
