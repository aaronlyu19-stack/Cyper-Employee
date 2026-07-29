package cn.caijiajia.accountingoperation.domain;

import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import lombok.Data;

/**
 * @description: 匹配结果
 * @author: xiajiyun
 * @createDate: 2021-07-05 11:01 上午
 */
@Data
public class MathReserveStatus {

    /**
     * 异常场景
     */
    private ReserveErrorCodeEnum code;

    private ReserveStatusEnum reserveStatusEnum;

}
