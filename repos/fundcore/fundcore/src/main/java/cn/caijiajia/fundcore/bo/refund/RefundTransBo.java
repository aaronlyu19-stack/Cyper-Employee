package cn.caijiajia.fundcore.bo.refund;

import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundTransBo implements Serializable {

    private static final long serialVersionUID = 1479284815770913064L;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 是否全部退货
     */
    private boolean isRefundAll;

    /**
     * 是否hold账到指定时间推送资方
     */
    private boolean isHold;

    /**
     * hold账推送日期
     */
    private Date holdDate;

    /**
     * 是否打标
     */
    private boolean isPasteTag;

    /**
     * 打标期数列表
     */
    private List<Integer> stagesOfPasteTag;

    /**
     * 退货日期
     */
    private Date refundTime;


}
