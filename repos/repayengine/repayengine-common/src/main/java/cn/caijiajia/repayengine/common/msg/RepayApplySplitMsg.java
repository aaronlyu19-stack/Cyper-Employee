package cn.caijiajia.repayengine.common.msg;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/12/8 07:31
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplySplitMsg extends BaseRepayEngineMsg {

    /**
     * 还款总金额
     */
    private Integer repayAmount;

    /**
     * 预拆分扣款单数量
     */
    private Integer splitCount;

    /**
     * 拆分金额列表
     */
    private List<Integer> splitAmountList;

    /***/
    private Map<String, String> extInfoMap;

}
