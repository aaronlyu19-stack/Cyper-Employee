package cn.caijiajia.payment.service.repository.bizdatastatistics.constants.strategy;

import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.IFingerPrintRawStrStrategy;
import cn.caijiajia.payment.service.repository.bizdatastatistics.dto.req.BizDataStatisticsReq;

/**
 * @author liMingLiang
 * @date 2019/12/16
 */
public class WeChatRefundSubmitRawStrStrategy implements IFingerPrintRawStrStrategy {

    @Override
    public String calc(BizDataStatisticsReq po) {
        return po.getBizDataCode().name() + "_" + po.getPayChannel().name();
    }
}
