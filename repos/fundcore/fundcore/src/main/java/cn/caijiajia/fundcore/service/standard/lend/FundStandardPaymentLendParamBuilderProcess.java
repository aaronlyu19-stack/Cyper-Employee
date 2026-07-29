package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 标准化payment放款参数构造类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardPaymentLendParamBuilderProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    public static final String TO_COMPANY = "TO_C";

    public static final String TO_PERSON = "TO_P";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> requestParams = new HashMap<>(32);

        LendForm lendForm = lendTransBo.getLendForm();
        String cardNo = BusinessTypeEnum.BALANCE_TRANSFER.equals(lendForm.getBizType()) ? lendForm.getCreditCardNo() : lendForm.getDebitCardNo();
        CustomerCardInfoBo cardByCardNo = fundCoreCustomerCardService.getCardByCardNo(lendForm.getUid(), cardNo, false, true);

        // 账户类型，判断对公还是对客户
        String accountType = getAccountType(lendForm);

        requestParams.put("uid", lendForm.getUid());
        requestParams.put("amount", lendForm.getAmount());
        requestParams.put("accountType", getAccountType(lendForm));

        // 如果是对公
        if (TO_COMPANY.equals(accountType)) {
            JSONObject extendInfo = lendForm.getExtField();

            if (extendInfo == null) {
                return createPausedProcessResult("扩展参数缺失商户信息" + lendForm.getBizSerial());
            }
            Optional.ofNullable(extendInfo.get("name")).ifPresent(value -> requestParams.put("name", value));
            Optional.ofNullable(extendInfo.get("cardNo")).ifPresent(value -> requestParams.put("cardNo", value));
            Optional.ofNullable(extendInfo.get("cardType")).ifPresent(value -> requestParams.put("cardType", value));
            Optional.ofNullable(extendInfo.get("payeeBankName")).ifPresent(value -> requestParams.put("payeeBankName", value));
            Optional.ofNullable(extendInfo.get("payeeBankFullname")).ifPresent(value -> requestParams.put("payeeBankFullname", value));
            Optional.ofNullable(extendInfo.get("payeeBankAssociatedCode")).ifPresent(value -> requestParams.put("payeeBankAssociatedCode", value));
            Optional.ofNullable(extendInfo.get("crtpvc")).ifPresent(value -> requestParams.put("crtpvc", value));
            Optional.ofNullable(extendInfo.get("crtcty")).ifPresent(value -> requestParams.put("crtcty", value));
            Optional.ofNullable(extendInfo.get("transactionChannelSource")).ifPresent(value -> requestParams.put("transactionChannelSource", value));

        } else {
            requestParams.put("name", lendForm.getCustName());
            requestParams.put("cardNo", cardNo);
            requestParams.put("cardType", Optional.ofNullable(cardByCardNo).map(CustomerCardInfoBo::getCardType).map(Enum::name).orElse(CardType.DEBIT.name()));
        }

        requestParams.put("bizCode", lendForm.getBank());
        requestParams.put("bizSerial", lendForm.getBizSerial());
        requestParams.put("merchDate", new Date());
        requestParams.put("remark", lendForm.getRemark());
        requestParams.put("product", lendForm.getProduct());

        lendTransBo.setPaymentLendParameters(requestParams);
        return createSuccessProcessResult();
    }

    private String getAccountType(LendForm lendForm) {
        boolean corporatePaymentFlag = lendForm.getExtField() != null
                && lendForm.getExtField().containsKey("corporatePaymentFlag")
                && lendForm.getExtField().getBoolean("corporatePaymentFlag");

        return corporatePaymentFlag ? TO_COMPANY : TO_PERSON;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
