package cn.caijiajia.channelcore.integration.http.feign.paymentengine;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.SignContractFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 调用PaymentEngine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/9
 */
@Slf4j
@Component("channelPaymentEngineDelegator")
public class PaymentEngineDelegator extends BaseDelegator {

    @Autowired
    private SignContractFeignClient signContractFeignClient;
    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    /**
     * 发起协议签约
     *
     * @param trySignContractReq 绑卡申请请求
     * @return TrySignContractResp
     */
    public TrySignContractResp trySignContract(TrySignContractReq trySignContractReq) {
        try {
            return signContractFeignClient.trySignContract(trySignContractReq);
        } catch (Exception e) {
            log.warn("发送payment绑卡异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
        }
    }

    /**
     * 确认协议签约
     *
     * @param confirmSignContractReq 绑卡验证请求
     * @return ComfirmSignContractResp
     */
    public ComfirmSignContractResp confirmSignContract(ComfirmSignContractReq confirmSignContractReq) {
        try {
            return signContractFeignClient.comfirmSignContract(confirmSignContractReq);
        } catch (Exception e) {
            log.warn("绑卡签约验证异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
        }
    }

    /**
     * 更新签约卡
     *
     * @param refreshSignCardReq 确认绑卡请求对象，包含绑卡所需的信息
     * @return 返回一个确认绑卡响应对象，包含绑卡操作的结果信息
     */
    public RefreshSignCardResp refreshSignCard(RefreshSignCardReq refreshSignCardReq) {
        try {
            return signContractFeignClient.refreshSignCard(refreshSignCardReq);
        } catch (Exception e) {
            log.warn("更新签约卡异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
        }
    }

    /**
     * 无码绑卡
     *
     * @param noCodeBindCardReq 无码绑卡请求
     * @return ConfirmNoCodeBindCardResp
     */
    public ConfirmNoCodeBindCardResp noCodeBindCard(NoCodeBindCardReq noCodeBindCardReq) {
        try {
            return bindCardFeignClient.noCodeBindCard(noCodeBindCardReq);
        } catch (Exception e) {
            log.warn("无码绑卡签约验证异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
        }
    }
}
