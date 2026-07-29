package cn.caijiajia.channelcoreapi.integration.paymentengine.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用PaymentEngine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class HbPaymentEngineDelegator extends BaseHbDelegator implements IPaymentEngineDelegator {

    @Autowired
    private BindCardFeignClient bindCardFeignClient;
    @Autowired
    private CardManageFeignClient cardManageFeignClient;
    @Autowired
    private CardDataFeignClient cardDataFeignClient;
    @Autowired
    private BankDataFeignClient bankDataFeignClient;
    @Autowired
    private UnBindCardFeignClient unBindCardFeignClient;
    @Autowired
    private SignContractFeignClient signContractFeignClient;

    @Override
    public BindCardSubmitBO tryBindCard(BindCardBO bindCardBO) {
        return super.apply(() -> {
            TryBindCardReq tryBindCardReq = BindCardMapping.INSTANCE.convertTryBindCardReq(bindCardBO);
            final TryBindCardResp tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);
            return BindCardMapping.INSTANCE.convertBindCardSubmitBO(tryBindCardResp);
        });
    }

    /**
     * 银行卡绑定校验
     *
     * @param bindCardConfirmBO 银行卡绑定校验请求
     * @return 银行卡绑定校验结果
     */
    @Override
    public BindCardConfirmSubmitBO confirmBindCard(BindCardConfirmBO bindCardConfirmBO) {
        return super.apply(() -> {
            ConfirmBindCardReq confirmBindCardReq = BindCardMapping.INSTANCE.convertConfirmBindCardReq(bindCardConfirmBO);
            final ConfirmBindCardResp confirmBindCardResp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
            return BindCardMapping.INSTANCE.convertConfirmBindCardSubmitBO(confirmBindCardResp);
        });
    }

    /**
     * 银行卡无码绑卡
     *
     * @param bindCardConfirmBO 确认绑卡请求对象，包含绑卡所需的信息
     * @return 返回一个确认绑卡响应对象，包含绑卡操作的结果信息
     */
    @Override
    public BindCardConfirmSubmitBO confirmNoCodeBindCard(BindCardConfirmBO bindCardConfirmBO) {
        return super.apply(() -> {
            ConfirmNoCodeBindCardReq confirmNoCodeBindCardReq = BindCardMapping.INSTANCE.convertConfirmNoCodeBindCardReq(bindCardConfirmBO);
            final ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = bindCardFeignClient.confirmNoCodeBindCard(confirmNoCodeBindCardReq);
            return BindCardMapping.INSTANCE.convertConfirmBindCardSubmitBO(confirmNoCodeBindCardResp);
        });
    }

    /**
     * 设置默认卡
     *
     * @param bindDefaultDebitCardBO 设置默认卡请求
     */
    @Override
    public BaseBindCardSubmitBO bindDefaultCard(BindDefaultDebitCardBO bindDefaultDebitCardBO) {
        return super.apply(() -> {
            BindDefaultCardReq bindDefaultCardReq = BindCardMapping.INSTANCE.convertBindDefaultCardReq(bindDefaultDebitCardBO);
            final BaseResp baseResp = bindCardFeignClient.bindDefaultCard(bindDefaultCardReq);
            return BindCardMapping.INSTANCE.convertBaseBindCardSubmitBO(baseResp);
        });
    }

    /**
     * 查询银行卡和资金包签约支付通道明细
     *
     * @param uid     uid
     * @param cardNo  卡号
     * @param bank    资方
     * @param assetId 资金包
     * @return 银行卡和资金包签约支付通道明细
     */
    @Override
    public CardContractChannelBO queryContractChannel(String uid, String cardNo, String bank, String assetId) {
        return super.apply(() -> {
            ContractChannelResp contractChannelResp = cardManageFeignClient.queryContractChannel(ContractChannelReq.builder().uid(uid).cardNo(cardNo).assetBank(BankEnum.valueOf(bank)).assetId(assetId).build());
            return BindCardMapping.INSTANCE.convertCardContractChannelBO(contractChannelResp);
        });
    }

    /**
     * 查询绑卡记录
     *
     * @param queryBindCardTransBO 请求参数，uid必传
     * @return 绑卡记录
     */
    @Override
    public List<BindCardTransBO> queryBindCardTrans(QueryBindCardTransBO queryBindCardTransBO) {
        return super.apply(() -> {
            CardTransReq cardTransReq = BindCardMapping.INSTANCE.convertCardTransReq(queryBindCardTransBO);
            CardTransResp cardTransResp = cardDataFeignClient.getCardTransList(cardTransReq);
            ValidateUtil.checkArgument(cardTransResp != null, ResponseEnum.CALL_EXTERNAL_ERROR, "查询绑卡记录异常");
            return BindCardMapping.INSTANCE.convertBindCardTransBOList(cardTransResp.getCardTransList());
        });

    }

    /**
     * 卡信息、协议号同步
     *
     * @param syncCardDataBO 参数对象
     * @return 卡id
     */
    @Override
    public String syncCardData(SyncCardDataBO syncCardDataBO) {
        return super.apply(() -> {
            NoCodeBindCardReq bindCardReq = BindCardMapping.INSTANCE.convertNoCodeBindCardReq(syncCardDataBO);
            if (CollectionUtils.isNotEmpty(syncCardDataBO.getContractBoList())) {
                List<NoCodeBindCardReq.ContractInfo> contractInfoList = syncCardDataBO.getContractBoList().stream().map(contractBO -> NoCodeBindCardReq.ContractInfo.builder()
                        .contractNo(contractBO.getContractNo())
                        .merchId(contractBO.getMerchId())
                        .shareFund(contractBO.getShareFund())
                        .thirdPartyChannel(ThirdPartyChannel.valueOf(contractBO.getThirdPartyChannel()))
                        .build()).collect(Collectors.toList());
                bindCardReq.setContractInfoList(contractInfoList);
            }
            ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = bindCardFeignClient.noCodeBindCard(bindCardReq);
            if (confirmNoCodeBindCardResp == null || StringUtils.isBlank(confirmNoCodeBindCardResp.getCardId())) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR);
            }
            return confirmNoCodeBindCardResp.getCardId();
        });
    }


    @Override
    public List<SupportBankBO> getBankList(String assetBank, String assetId) {
        return super.apply(() -> {
            BankInfoQueryReq bankInfoQueryReq = new BankInfoQueryReq();
            bankInfoQueryReq.setAssetBank(assetBank);
            bankInfoQueryReq.setAssetId(assetId);
            bankInfoQueryReq.setBankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.getCode());
            List<BankInfoQueryResp> bankList = bankDataFeignClient.getBankList(bankInfoQueryReq);
            return bankList.stream().map(BindCardMapping.INSTANCE::convertSupportCardBO).collect(Collectors.toList());
        });
    }


    @Override
    public BaseBindCardSubmitBO unBindCard(UnBindCardBO unBindCardBO) {
        return super.apply(() -> {
            UnBindCardReq unBindCardReq = BindCardMapping.INSTANCE.convertUnBindCardReq(unBindCardBO);
            final BaseResp baseResp = unBindCardFeignClient.unBindCard(unBindCardReq);
            return BindCardMapping.INSTANCE.convertBaseBindCardSubmitBO(baseResp);
        });
    }


    @Override
    public BindCardSubmitBO trySignContract(BindCardBO bindCardBO) {
        return super.apply(() -> {
            TrySignContractReq trySignContractReq = BindCardMapping.INSTANCE.convertToTrySignContractReq(bindCardBO);
            TrySignContractResp trySignContractResp = signContractFeignClient.trySignContract(trySignContractReq);
            return BindCardMapping.INSTANCE.convertToBindCardSubmitBO(trySignContractResp);
        });
    }

    @Override
    public BindCardConfirmSubmitBO confirmSignContract(BindCardConfirmBO bindCardConfirmBO) {
        return super.apply(() -> {
            ComfirmSignContractReq confirmSignContractReq = new ComfirmSignContractReq();
            confirmSignContractReq.setBizSerial(bindCardConfirmBO.getChannelBindCardSerial());
            confirmSignContractReq.setVerifyValue(bindCardConfirmBO.getVerifyCode());
            ComfirmSignContractResp comfirmSignContractResp = signContractFeignClient.comfirmSignContract(confirmSignContractReq);
            return BindCardMapping.INSTANCE.convertToBindCardConfirmSubmitBO(comfirmSignContractResp);
        });
    }

    @Override
    public RefreshSignCardResultBO refreshSignCard(RefreshSignCardBO refreshSignCardBO) {
        return super.apply(() -> {
            RefreshSignCardReq refreshSignCardReq = BindCardMapping.INSTANCE.convertToRefreshSignCardReq(refreshSignCardBO);
            RefreshSignCardResp refreshSignCardResp = signContractFeignClient.refreshSignCard(refreshSignCardReq);
            return BindCardMapping.INSTANCE.convertToRefreshSignCardResultBO(refreshSignCardResp);
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_PAYMENT_ERROR.getMsg();
    }
}
