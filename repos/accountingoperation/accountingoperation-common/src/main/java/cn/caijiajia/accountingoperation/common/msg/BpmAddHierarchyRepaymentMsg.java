package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-17
 * Time: 7:32 下午
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BpmAddHierarchyRepaymentMsg {
    /**
     * 发起人id
     */
    private String startUid;
    /**
     * 字表数据
     */
    private String zdata;
    /**
     * 订单号
     */
    private String orderNo;

    private String issue;
    /**
     * 描述
     */
    private String operator;
    /**
     * 还款入账顺序
     */
    private String startName;
    /**
     * 其中#为工单状态，分别为 :
     * STATUS_APPROVED   已结案（审批全部通过）
     * STATUS_REJECTED  被踢退
     */
    private String status;

    private String dataMap;

}
