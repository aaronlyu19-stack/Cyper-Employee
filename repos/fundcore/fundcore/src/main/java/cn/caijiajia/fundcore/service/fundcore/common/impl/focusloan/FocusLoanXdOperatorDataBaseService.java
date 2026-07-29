package cn.caijiajia.fundcore.service.fundcore.common.impl.focusloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 小贷授信成功后，需要同步落授信记录：creditInfo
 *
 * @author 黄士民
 * @date 2024/9/5 14:39
 */
@Slf4j
@Service
public class FocusLoanXdOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;

    /**
     * 小贷提审过后，同步更新授信表。记录小贷uid。
     * 授信数据来源为：通知小贷额度后，同步返回的额度产品信息
     *
     * @param context
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doAfterPortraitQuery(ProcessContext context) {

        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        String needCreditApply = (String) context.getFacts().get(DecisionInputConstant.NEED_CREDIT_APPLY);
        // 不需要授信，可能走的场景是调额。不需要落授信信息
        if (YesNoEnum.NO.name().equals(needCreditApply)) {
            return;
        }

        CreditPortraitResult creditPortraitResult = lendTransBo.getLendProcess().getCreditPortraitResult();

        // 保存授信信息
        saveCreditInfo(creditPortraitResult, lendTransBo);
    }

    /**
     * 保存授信记录、授信快照
     *
     * @param creditPortraitResult 审核结果
     * @param lendTransBo          业务流上下文
     */
    private void saveCreditInfo(CreditPortraitResult creditPortraitResult, LendTransBo lendTransBo) {
        List<CreditInfoWithBLOBs> creditInfoList = creditPortraitResult.getCreditInfoList();
        String uid = lendTransBo.getUid();
        String bank = lendTransBo.getBank();

        for (CreditInfoWithBLOBs creditInfo : creditInfoList) {
            CreditInfoWithBLOBs localCreditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(uid)
                    .bank(bank)
                    .shareGroup(creditInfo.getShareGroup())
                    .build());

            // 存在授信记录，更新额度
            if (localCreditInfo != null) {
                creditInfoService.updateLocalCreditInfoByInfo(localCreditInfo, creditInfo);
                continue;
            }

            creditInfo.setUid(lendTransBo.getUid());
            creditInfo.setChannel(lendTransBo.getBank());
            // 本次上游提交流水号
            creditInfo.setRsv3(lendTransBo.getBizSerial());
            // 本次申请号
            creditInfo.setRsv1(lendTransBo.getLendProcess().getPortraitApplyNo());
            // 兜底判断下小贷uid是否为空
            if (StringUtils.isBlank(creditInfo.getCreditNo())) {
                creditInfo.setCreditNo(creditPortraitResult.getOpenId());
            }
            // 小贷状态
            creditInfo.setCreditStatus(StatusEnum.SUCCESS.name());
            // 小贷返回结果
            creditInfo.setResponseInfo(JSONObject.toJSONString(creditPortraitResult));
            creditInfoService.insertCreditInfoAllData(creditInfo);
        }


    }

    @Override
    public String getBank() {
        return BankEnum.FOCUS_LOAN_XD.name();
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();

        // 这里是贷中授信，需要拿额度系统的额度，业务类型就选择上游传的借款业务类型
        List<CustomerLimitGroupLevelInfo> creditLimitList = focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfoList(lendForm.getUid(), lendForm.getBizType());

        if (creditLimitList.isEmpty()) {
            throw new CjjClientException(ErrorResponse.LIMIT_QUERY_ERROR_CODE, ErrorResponse.LIMIT_QUERY_ERROR_MSG);
        }

        // 通知小贷额度信息
        CreditPortraitResult result = sendFocusLoanResult(lendTransBo, creditLimitList);

        lendTransBo.getLendProcess().setCreditPortraitResult(result);

        // 更新授信表
        saveCreditInfo(result, lendTransBo);
    }

    /**
     * 同步小贷授信结果异常
     *
     * @param lendTransBo
     * @param creditLimitList
     * @return
     */
    private CreditPortraitResult sendFocusLoanResult(LendTransBo lendTransBo, List<CustomerLimitGroupLevelInfo> creditLimitList) {
        // 请求网关的参数
        JSONObject paramJson = new JSONObject();
        paramJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getCreditApplyNo());
        paramJson.put("creditLimitList", creditLimitList);

        // 贷前拿风控给的结果，贷中/调额默认通过
        paramJson.put("status", "ACCEPTED");
        paramJson.put(GwParamKeyConstant.OPEN_ID, lendTransBo.getLendProcess().getCreditResult().getOpenId());


        CreditPortraitResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                TransCodeEnum.CREDIT_APPLY_NOTICE, paramJson.toJSONString(), CreditPortraitResult.class);

        // 状态为成功或者失败，则继续往下走，否则继续提交
        if (result == null || !BIZ_FINALLY_STATUS.contains(result.getStatus()) || CollectionUtils.isEmpty(result.getCreditInfoList())) {
            throw new CjjClientException(500, "同步小贷额度异常");
        }

        return result;
    }

    @Override
    public void doAfterCreditFail(ProcessContext context) {
        super.doAfterCreditFail(context);
    }

    /**
     * 放款成功后上传借款合同、担保合同、征信协议，并通知小贷
     *
     * @param context
     */
    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        super.doAfterLendSuccess(context);
    }

    /**
     * 放款失败后，上传征信协议，并通知小贷
     *
     * @param context
     */
    @Override
    public void doAfterLendFail(ProcessContext context) {
        super.doAfterLendFail(context);
    }

}
