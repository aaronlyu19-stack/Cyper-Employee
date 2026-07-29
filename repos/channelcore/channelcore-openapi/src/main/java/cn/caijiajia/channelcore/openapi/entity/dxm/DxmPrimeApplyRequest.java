package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * 度小满权益下单请求
 * @author lianting
 * @create 2025/02/14 16:53
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DxmPrimeApplyRequest extends RestFulRequestBody {

    /**
     * 外部用户id
     */
    private String userId;

    /**
     * 权益订单 ID
     */
    private String primeOrderId;
    /**
     * 权益权益试算金额
     */
    private Long trialAmount;

    /**
     * 权益包 ID
     */
    private String primePackageId;

    /**
     * 权益包售卖方式：1-先享后付，2-先付后享
     */
    private Integer saleType;

    /**
     * 权益包付款方式：1-一笔扣款，2-分期付款
     */
    private Integer payType;


}
