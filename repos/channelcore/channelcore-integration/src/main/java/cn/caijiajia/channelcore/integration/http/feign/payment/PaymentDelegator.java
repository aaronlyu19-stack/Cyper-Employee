package cn.caijiajia.channelcore.integration.http.feign.payment;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import cn.caijiajia.paymentengine.feignclient.CardManageFeignClient;
import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用Payment应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/9
 */
@Slf4j
@Component("channelPaymentDelegator")
public class PaymentDelegator extends BaseDelegator {

    @Autowired
    private BindCardFeignClient bindCardFeignClient;
    @Autowired
    private CardManageFeignClient cardManageFeignClient;
    @Autowired
    private CardBinFeignClient cardBinFeignClient;
    @Autowired
    private BankDataFeignClient bankDataFeignClient;

    /**
     * 银行卡绑定申请
     *
     * @param tryBindCardReq
     * @return
     */
    public TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq) {
        try {
            return bindCardFeignClient.tryBindCard(tryBindCardReq);
        } catch (Exception e) {
            log.warn("发送payment验证码异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
        }
    }

    /**
     * 银行卡绑定校验
     *
     * @param confirmBindCardReq
     * @return
     */
    public ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        try {
            return bindCardFeignClient.confirmBindCard(confirmBindCardReq);
        } catch (Exception e) {
            log.warn("绑卡签约验证异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
        }
    }

    /**
     * 银行卡无码绑卡
     *
     * @param confirmBindCardReq 确认绑卡请求对象，包含绑卡所需的信息
     * @return 返回一个确认绑卡响应对象，包含绑卡操作的结果信息
     * @throws ServiceException 如果绑卡签约验证过程中发生异常，将抛出此自定义服务异常
     */
    public ConfirmNoCodeBindCardResp confirmNoCodeBindCard(ConfirmNoCodeBindCardReq confirmBindCardReq) {
        try {
            // 调用远程服务进行无验证码确认绑卡操作
            return bindCardFeignClient.confirmNoCodeBindCard(confirmBindCardReq);
        } catch (Exception e) {
            // 记录绑卡签约验证异常日志
            log.warn("绑卡签约验证异常", e);
            // 抛出自定义服务异常，指明绑卡错误
            throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
        }
    }

    /**
     * 设置默认卡
     *
     * @param bindDefaultCardReq
     * @return
     */
    public void bindDefaultCard(BindDefaultCardReq bindDefaultCardReq) {
        try {
            BaseResp baseResp = bindCardFeignClient.bindDefaultCard(bindDefaultCardReq);
            if (baseResp == null || !baseResp.getHbCode().equals(HBCode.HBCODE_SUCCESS_CODE.getCode())) {
                final String msg = Optional.ofNullable(baseResp).map(BaseResp::getMessage).orElse(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getMsg());
                throw new ServiceException(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getCode(), msg);
            }
        } catch (Exception e) {
            log.warn("绑卡签约验证异常", e);
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getMsg());
        }
    }

    /**
     * 获取银行卡信息
     * @param cardNo 卡号
     * @return 卡Bin信息
     */
    public CardBinResp getCardBinInfo(String cardNo) {
        try {
            return cardBinFeignClient.getCardBin(cardNo,null,null);
        } catch (Exception e) {
            final String logERRO = "银行卡Bin查询异常";
            log.warn(logERRO,e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
                    , logERRO);
        }
    }
    
    /**
     * 获取支持的银行信息
     * @param assetBank 资金
     * @param assetId 资金包
     * @return 支持的银行信息
     */
    public List<BankInfoQueryResp> getSupportBankInfo(String assetBank, String assetId) {
        try {
            return bankDataFeignClient.getBankList(BankInfoQueryReq.builder()
                    .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.getCode())
                    .assetBank(EnumUtil.contains(BankEnum.class,assetBank)?assetBank:null)
                    .assetId(assetId)
                    .build())
                    ;
        } catch ( Exception e) {
            final String logErro = "支持的银行卡列表异常";
            log.warn(logErro,e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
                    , logErro);
        }
    }
    
    /**
     * 查询银行卡和资金包签约支付通道明细
     *
     * @param contractChannelReq
     * @return
     */
    public ContractChannelResp queryContractChannel(ContractChannelReq contractChannelReq) {
        return cardManageFeignClient.queryContractChannel(contractChannelReq);
    }

}
