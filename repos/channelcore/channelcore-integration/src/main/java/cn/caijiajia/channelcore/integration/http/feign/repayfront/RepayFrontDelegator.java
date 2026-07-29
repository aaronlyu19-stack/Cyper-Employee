package cn.caijiajia.channelcore.integration.http.feign.repayfront;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.repayfront.common.req.RepayToolCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 调用外部应用RepayFront相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/5/12
 */
@Slf4j
@Component("ChannelRepayFrontDelegator")
public class RepayFrontDelegator extends BaseDelegator {

    @Autowired
    private RepayFrontFeignClient repayFrontFeignClient;

    /**
     * 还款校验(线上)
     *
     * @param repaymentCheckReq
     * @return
     */
    public RepaymentCheckResp repayCheck(RepaymentCheckReq repaymentCheckReq) {
        try {
            return repayFrontFeignClient.repayCheck(repaymentCheckReq);
        } catch (Exception e) {
            log.error("repay front check call error", e);
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_FRONT_CALL_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_FRONT_CALL_ERROR.getMsg());
        }
    }

    /**
     * 校验支付工具是否支持
     *
     * @param repayToolCheckReq
     * @return
     */
    public RepayToolCheckResp repayToolCheck(RepayToolCheckReq repayToolCheckReq) {
        return repayFrontFeignClient.repayToolCheck(repayToolCheckReq);
    }
}
