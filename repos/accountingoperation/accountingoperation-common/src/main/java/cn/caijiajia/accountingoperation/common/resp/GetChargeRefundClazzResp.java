package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeRefundClazzResp {

    /**
     * 退款分类
     */
    private String refundClazz;

    /**
     * 相应码
     */
    private int code;

    /**
     * 注释
     */
    private String desc;

    /**
     * 退款原因
     */
    private String refundReson;

    /**
     * 退款原因code
     */
    private String resonCode;

}
