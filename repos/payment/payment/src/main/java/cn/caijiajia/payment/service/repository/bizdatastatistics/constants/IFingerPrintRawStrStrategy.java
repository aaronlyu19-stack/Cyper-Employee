package cn.caijiajia.payment.service.repository.bizdatastatistics.constants;

import cn.caijiajia.payment.service.repository.bizdatastatistics.dto.req.BizDataStatisticsReq;

/**
 * @author liMingLiang
 * @date 2019/12/16
 */
@FunctionalInterface
public interface IFingerPrintRawStrStrategy {

    String calc(BizDataStatisticsReq po);
}
