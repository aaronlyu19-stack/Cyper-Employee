package cn.caijiajia.hbloandeal.form;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.VcodeTemplate;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;

@Setter
@Getter
public class VCodeV2Form {
    private String phoneNum;
    // REGISTER:注册,RESET_LOGIN_PWD:重置密码,MODIFY_PAY_PWD:修改密码,
    // BIND_DEBIT:绑卡,LEND:借款,REPAYMENT:还款,COMMON:通用,CASH_LEND:现金贷,CREDIT_REPAY:信用卡还款
    @NotNull
    private VcodeTemplate vcodeTemplate;
    private String smsType;
    // BIND_DEBIT、REPAYMENT、LEND 该字段有就传
    private String bank; // 银行渠道
    private String assetId;
    // REPAYMENT、LEND 场景必须传
    private String cardId;
    // BIND_DEBIT 场景必须传
    private String cardNo;
    private String cardType;
    // BIND_DEBIT 场景绑定第一张卡时需要传
    private String idNo;
    private String name;
    private String loanLifeToken;//借款生命周期token

    public void validateSend() {
        if (StringUtils.isEmpty(cardId) && StringUtils.isEmpty(cardNo)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE,
                    GlobalErrorResponseConstants.REQUEST_ERROR_MESSAGE,
                    ErrorResponseConstants.VCODEV2_PARAMS_ERROR_MESSAGE);
        }
    }
}
