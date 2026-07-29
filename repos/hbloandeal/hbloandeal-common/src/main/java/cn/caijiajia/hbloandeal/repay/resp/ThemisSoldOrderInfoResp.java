package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

/**
 * Themis 出让订单信息返回
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemisSoldOrderInfoResp {

    /**
     * 受让方机构名称
     */
    private String soldTo;

    /**
     * 受让方机构 Code
     */
    private String soldToCode;

    /**
     * 出让时间
     */
    private String soldTime;

    /**
     * 联系电话（可为空）
     */
    private String contactPhone;

    /**
     * 是否支持线上还款
     */
    private Boolean supportOnlineRepay;
}
