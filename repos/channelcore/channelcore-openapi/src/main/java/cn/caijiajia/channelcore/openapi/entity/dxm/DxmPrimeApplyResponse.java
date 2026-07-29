package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

/**
 * 度小满权益下单响应
 * @author lianting
 * @create 2025/02/14 16:53
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DxmPrimeApplyResponse extends DefaultResponseBody {
        /**
         * 机构权益订单 ID
         */
        private String instPrimeOrderId;
        /**
         * 总金额（单位：分）
         */
        private Long amount;
        /**
         * 已付金额（单位：分）
         */
        private Long paidAmount=0L;
        /**
         * 退款金额（单位：分）
         */
        private Long refundAmount=0L;
        /**
         * 订单状态：2-下单完成 3-下单失败 4-已取消
         */
        private Integer status=2;
        /**
         * 生效状态：1-待生效、2-生效中、3-已失效
         */
        private Integer validStatus=1;
        /**
         * 可支付状态：0-不可支付, 1-可支付
         */
        private Integer payableStatus=0;
        /**
         * 可退款状态：0-不可退款, 1-可退款
         */
        private Integer refundableStatus=0;

}
