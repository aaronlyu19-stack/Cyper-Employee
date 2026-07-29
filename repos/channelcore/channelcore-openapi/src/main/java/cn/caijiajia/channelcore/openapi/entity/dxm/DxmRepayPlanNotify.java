package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRepayPlanNotify implements Serializable {


    private static final long serialVersionUID = -7003497530566506054L;
    /**
     * 合作机构借据 ID
     */
    private String instLoanId;
    /**
     * 客户 ID
     */
    private Long customerId;
    /**
     * 变更流水号，保障同一个客户 同一笔借据每次变更唯一
     */
    private String changeSerialNo;
    /**
     * 变更类型：1-逾期跑批（含宽限期内） 2-人工减免 3-账务修复
     */
    private Integer changeType;
    /**
     * 减免类型 List，字段参考reduceFee（本次还款新增减 免）
     */
    private List<ReduceFeeInfo> reduceFeeList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReduceFeeInfo {
        /**
         * 0-减免本金
         * 1-减免利息
         * 2-减免费用
         * 3-减免罚息
         * 4-减免逾期
         * 5-减免违约金
         * 7-减免服务费
         * 8-减免账号管理费
         */
        private Integer amountType;
        /**
         * 减免金额
         */
        private Long reduceAmount;
        /**
         * 减免类型 1-人工减免 2-优惠券减免 7-合规减免
         */
        private Integer reduceType;
        /**
         * 还款期序（自定义减免规则必 传，不传默认为按期逐期减 免）
         */
        private Integer period;
    }
}
