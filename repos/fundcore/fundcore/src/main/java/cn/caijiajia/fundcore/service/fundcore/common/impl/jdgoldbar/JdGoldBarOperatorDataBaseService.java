package cn.caijiajia.fundcore.service.fundcore.common.impl.jdgoldbar;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/19
 */
@Slf4j
@Service
public class JdGoldBarOperatorDataBaseService extends OperatorDataBaseAdapter {
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private FirstLoanTagService firstLoanTagService;
    /**
     * 账户状态正常
     */
    private static final String ACTIVE_STATUS = "ACTIVE";
    @Override
    public String getBank() {
        return BankEnum.JDGOLDBAR.name();
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context){
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        this.firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (StatusEnum.SUCCESS.equals(creditResult.getStatus())) {
            //调用资方实时额度查询接口
            JSONObject jsonObject = new JSONObject();
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(lendTransBo.getUid(), lendTransBo.getBank(), TransType.CREDIT_ADMISSION.name());
            jsonObject.put(GwParamKeyConstant.UID, lendTransBo.getUid());
            jsonObject.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
            CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_REAL_ACCOUNT, JSON.toJSONString(jsonObject), CreditRealAccountResult.class);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                if (ACTIVE_STATUS.equals(result.getRealAccountStatus())) {
                    creditInfoService.insertOrUpdateCreditInfoRecordAndNotifyChange(lendTransBo, result);
                } else {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                    creditInfoService.updateAccountStatusAndFundInterestRateById(creditInfo.getId(), convertRealStatus(result.getRealAccountStatus()), null);

                }
            }
        }

    }

    private String convertRealStatus (String realAccountStatus){
        switch (realAccountStatus) {
            case "ACTIVE":
                return "0";
            case "CLOES":
                return "3";
            case "LOCK":
                return "4";
            default:
                return "";
        }
    }

}
