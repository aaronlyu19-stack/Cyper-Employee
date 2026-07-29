package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import lombok.*;

import java.util.List;

/**
 * 拆单对象结果
 * @author xiayu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SplitFactBo {

    /**
     * 扣款类型（逾期、非逾期）
     */
    private DeductTagEnum deductTag;

    /**
     * 拆单订单集合
     */
    private List<String> orderList;

    /**
     * 依赖还款流水号（用做通知上一笔还款）
     */
    private String dependentSerial;

}
