package cn.caijiajia.repayengine.domain.bill.deduct.extend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/4/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareInfo {

    /**
     * 分账业务编码
     */
    private String shareCode;

    /**
     * 分账金额
     */
    private Integer shareAmount;
}
