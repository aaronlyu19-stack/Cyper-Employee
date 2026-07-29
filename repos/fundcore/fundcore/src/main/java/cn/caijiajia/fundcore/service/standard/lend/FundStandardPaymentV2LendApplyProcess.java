package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Payment打款2.0 放款申请
 *
 * @author huchen
 * @date 2025/12/21
 */

@Service
@Slf4j
public class FundStandardPaymentV2LendApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private RedisSerivce redisSerivce;
    public static final String TO_COMPANY = "TO_C";
    public static final String TO_PERSON = "TO_P";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        MerchPayFormReq requestParams;
        try {
            // 构建请求参数
            requestParams = buildPaymentLendParameters(lendTransBo);
        } catch (Exception e) {
            log.warn("构建payment打款参数异常{}", lendTransBo.getBizSerial(), e);
            return createPausedProcessResult("构建payment打款参数异常");
        }
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.LEND_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);
            paymentFeignClient.merchPayV2(requestParams);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("payment_v2_lend_error{}", lendTransBo.getBizSerial(), e);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 构建payment打款参数
     *
     * @param lendTransBo lendTransBo
     * @return {@link JSONObject }
     */
    private MerchPayFormReq buildPaymentLendParameters(LendTransBo lendTransBo) {
        MerchPayFormReq requestParams = new MerchPayFormReq();
        LendForm lendForm = lendTransBo.getLendForm();
        String cardNo = lendForm.getDebitCardNo();
        // 账户类型，判断对公还是对客户
        String accountType = getAccountType(lendForm);
        requestParams.setUid(lendTransBo.getUid());
        requestParams.setLargeAmount(Long.valueOf(lendForm.getAmount()));
        requestParams.setAccountType(AccountTypeEnum.valueOf(accountType));
        requestParams.setName(lendForm.getCustName());
        requestParams.setName(lendForm.getCustName());
        requestParams.setCardNo(cardNo);
        requestParams.setCardType(CardTypeEnum.DEBIT);
        requestParams.setBizCode(lendTransBo.getAssetId());
        requestParams.setBizSerial(lendForm.getBizSerial());
        requestParams.setMerchDate(new Date());
        requestParams.setRemark(lendForm.getRemark());
        requestParams.setProduct(lendForm.getProduct());
        requestParams.setEntityTypeEnum(EntityTypeEnum.SH);
        return requestParams;
    }

    /**
     * 获取帐户类型
     *
     * @param lendForm 借出形式
     * @return {@link String }
     */
    private String getAccountType(LendForm lendForm) {
        boolean corporatePaymentFlag = lendForm.getExtField() != null
                && lendForm.getExtField().containsKey("corporatePaymentFlag")
                && lendForm.getExtField().getBoolean("corporatePaymentFlag");
        return corporatePaymentFlag ? TO_COMPANY : TO_PERSON;
    }

}
