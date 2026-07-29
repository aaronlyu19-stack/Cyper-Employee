package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import lombok.Data;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2021-09-24 3:49 下午
 */
@Data
public class OfflineReserveRepayResultBo {

    /**
     * 逾期
     */
    private OfflineReserveRepayReq reserveRepayReqExceed;

    /**
     * 非逾期
     */
    private OfflineReserveRepayReq reserveRepayReqLending;

}
