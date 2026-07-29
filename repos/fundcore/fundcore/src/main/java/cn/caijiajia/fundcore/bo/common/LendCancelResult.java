package cn.caijiajia.fundcore.bo.common;


import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 放款撤销结果类
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCancelResult implements IBaseResult {
    /**
     * 额度支用是否受理成功
     */
    private StatusEnum status;

    /**
     * 放款订单号
     */
    private String orderNo;

    /**
     * 资方借据号
     */
    private String loanNo;

    /**
     * 资方生成合同号
     */
    private String contractNo;

    /**
     * 申请流水号
     */
    private String applyNo;

    /**
     * 产品编号
     */
    private String assetId;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
