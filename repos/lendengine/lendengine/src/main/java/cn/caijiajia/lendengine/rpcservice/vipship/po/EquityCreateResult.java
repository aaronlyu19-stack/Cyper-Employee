package cn.caijiajia.lendengine.rpcservice.vipship.po;


import lombok.*;

/**
 * 权益创建出参
 *
 * @author 付晓飞
 * @date 2025/6/7 11:01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityCreateResult {

    /**
     * 标题
     */
    private String equityTitle;

    /**
     * 描述
     */
    private String equityDesc;

    /**
     * 权益金额（分）
     */
    private Integer equityAmount;

    /**
     * 权益订单号
     */
    private String equityOrderNo;

    /**
     * 权益产品编码
     */
    private String equityProductCode;

    /**
     * 权益产品类
     */
    private String equityProductClass;

}
