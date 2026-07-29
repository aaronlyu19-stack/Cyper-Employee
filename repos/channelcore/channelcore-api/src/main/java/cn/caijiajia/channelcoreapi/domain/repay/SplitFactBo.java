package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.repay.DeductTagEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 人工扣款拆分结果
 *
 * @author liuchenglong
 * @date 2025-05-07 13:32
 */
@Getter
@Setter
@ToString
public class SplitFactBo {

    /**
     * 人工扣款结果状态
     */
    private DeductTagEnum deductTag;

    /**
     * 订单号集合
     */
    private List<String> orderList;

    /**
     * 依赖流水号
     * 逾期结清人工扣款，会拆成两笔；
     * 逾期部分，该参数为空；
     * 结清部分，该参数为对应逾期部分的流水号。
     */
    private String dependentSerial;
}
