package cn.caijiajia.accountingoperation.common.bo.kuaiyu;

import lombok.*;

import java.util.List;

/**
 * date 2019/11/4
 * time 上午11:31
 *
 * @author lilongsheng
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KuaiyuFeeRepayBo {
    /**
     * 订单号
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 本次还款分期号数
     */
    private List<Integer> stageNos;
}
