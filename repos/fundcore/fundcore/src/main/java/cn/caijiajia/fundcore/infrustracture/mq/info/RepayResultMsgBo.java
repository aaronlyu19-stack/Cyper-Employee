package cn.caijiajia.fundcore.infrustracture.mq.info;

import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 还款结果消息
 *
 * @author zengxiaojie
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultMsgBo {

    private String uid;

    private String stageOrderNo;

    private String result;

    /**
     * 还款模式
     * OFFLINE,
     * ONLINE
     */
    private String repayMode;

    private String bank;

    private String assetId;

    /**
     * 提前结清标志
     */
    private boolean settleFlag;

    /**
     * 类型，默认是 REPAY，大兴退单：REFUND
     */
    private String type;

    private List<StagePlan> stagePlans;

    /**
     * 扩展字段，大兴退单里面有 bizDate, refundDate
     */
    private Map<String,Object> extInfoMap;


}
