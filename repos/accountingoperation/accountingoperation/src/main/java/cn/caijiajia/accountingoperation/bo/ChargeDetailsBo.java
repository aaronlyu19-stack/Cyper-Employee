package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Date:2018/11/28
 * Time:下午2:40
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargeDetailsBo {
    List<OverFlowPayment> overFlowPayments = Lists.newArrayList();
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

}
