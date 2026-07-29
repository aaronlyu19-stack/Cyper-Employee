package cn.caijiajia.accountingoperation.common.resp;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午4:41
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeDetailsResp {
    List<ChargeDetailsResp> chargeDetailsResps = Lists.newArrayList();

    /**
     * 总共条数
     */
    private Integer totalSize;

    /**
     *  总转账金额
     */
    private Long totalTransAmount;

    /**
     * 总入账金额
     */
    private Long totalEnterAmount;

    /**
     * 总退款金额
     */
    private Long totalRefundAmount;

    /**
     *  溢缴款
     */
    private Long totalOverFlowAmount;

    /**
     * 操作人员所属组，operate：运营，other: 其他
     */
    private String operatorGroup;

}
