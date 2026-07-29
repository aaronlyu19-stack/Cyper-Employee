package cn.caijiajia.repayengineapi.integration.bo;

import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款试算请求
 * @description: 还款试算请求
 * @author: wuqingwu
 * @create: 2024/09/26 15:26
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialReqBo {

    /**
     * 还款试算流水号
     */
    private String bizSerial;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 还款日期
     */
    private Date repayDay;
    /**
     * 是否按金额还款
     * Y、N
     */
    private String inputAmount;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 还款订单列表
     */
    private List<RepayApplyStagePlanItem> stagePlanItemList;
}
