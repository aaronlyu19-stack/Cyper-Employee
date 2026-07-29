package cn.caijiajia.payment.service.repository.bizdatastatistics.dto.req;

import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.BizDataCode;
import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.BizDataPayChannel;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/12/16
 */
@Data
public class BizDataStatisticsReq {

    private BizDataCode bizDataCode;

    private BizDataPayChannel payChannel;

    public static BizDataStatisticsReq of(BizDataCode bizDataCode, BizDataPayChannel payChannel) {
        BizDataStatisticsReq req = new BizDataStatisticsReq();
        req.bizDataCode = bizDataCode;
        req.payChannel = payChannel;
        return req;
    }
}
