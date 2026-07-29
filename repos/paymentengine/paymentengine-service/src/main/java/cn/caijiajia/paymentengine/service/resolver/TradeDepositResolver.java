package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.paymentengine.common.configuration.DepositAccountInfoConfig;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositExtFieldBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositPayRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.service.base.AbstractCommonDepositResolver;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 15:32
 */
@Service
@Slf4j
public class TradeDepositResolver extends AbstractCommonDepositResolver {
    @Autowired
    private PaymentengineConfigs configs;

    @Autowired
    private IPayService payService;

    @Override
    public DepositExtFieldBo preDeposit(DepositTradeBo depositTradeBo) {
        //todo：通知结算系统

        return buildPreNoticeResp(depositTradeBo, DepositHandleSubStatusEnum.PRDEPOSIT);
    }

    @Override
    public DepositExtFieldBo afterDeposit(DepositTradeBo depositTradeBo, DepositExtFieldBo depositExtFieldBo) {

        noticeSettlementDepositResult(depositTradeBo.getApplyNo());
        return DepositExtFieldBo.builder()
                .applyNo(depositTradeBo.getApplyNo())
                .subDepositStatus(DepositHandleSubStatusEnum.AFTERDEPOSIT.name()).build();

    }

    @Override
    public DepositPayRespBo pay(DepositTradeBo depositTradeBo) {
        /*2. 调内部支付逻辑   */
        //2.1 构建请求体
        //取配置文件的信息
        DepositAccountInfoConfig depositAccountInfoMapping = configs.getDepositAccountInfos();
        DepositAccountInfoConfig.DepositAccountInfo depositAccountInfo = depositAccountInfoMapping.getDepositAccountInfo(depositTradeBo.getAssetBank(), depositTradeBo.getProduct(), depositAccountInfoMapping);
        if (depositAccountInfo == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ILLEGAL_CONFIG_ERROR, configs.getDepositAccountInfos());
        }
        //构建payInfo
        MerchPayReq payInfo = buildPayInfo(depositTradeBo, depositAccountInfo);
        //构建支付请求体
        PayInput payInput = buildPayInput(depositTradeBo);
        payInput.setPayInfo(JSON.toJSONString(payInfo));
        payInput.setPayBizType(PayBizTypeCode.MERCH_PAY);
        //2.2 开始调用
        PayTradeOutput payTradeOutput = payService.submit(payInput);
        return convertPayOutputToRespBo(payTradeOutput, depositTradeBo);
    }

    private MerchPayReq buildPayInfo(DepositTradeBo depositTradeBo, DepositAccountInfoConfig.DepositAccountInfo depositAccountInfo) {
        /**
         *由于payment不区分flash_pay和flash_pay_BXBANK，所以需要转换
         *
         **/
        return MerchPayReq.builder().accountType(AccountTypeEnum.TO_C)
                .largeAmount(depositTradeBo.getAmount())
                .bizCode(depositTradeBo.getBizCode())
                .bizSerial(depositTradeBo.getApplyNo())
                .cardNo(depositAccountInfo.getCardNo())
                .cardType(depositAccountInfo.getCardType())
                .name(depositAccountInfo.getName())
                .payeeBankAssociatedCode(depositAccountInfo.getPayeeBankAssociatedCode())
                .payeeBankFullname(depositAccountInfo.getPayeeBankFullname())
                .payeeBankName(depositAccountInfo.getPayeeBankName())
                .product(convertProduct(depositTradeBo.getProduct()))
                .remark(depositTradeBo.getDepositRemark())
                .uid(depositTradeBo.getUid()).build();

    }

    private String convertProduct(String product) {
        //if(PCProductCode.FLASH_PAY_BXBANK.name().equals(product) || PCProductCode.FLASH_PAY_WEBANK.name().equals(product)){
        // return PCProductCode.FLASH_PAY.name();
        // } //payment 做映射
        return product;


    }
}
