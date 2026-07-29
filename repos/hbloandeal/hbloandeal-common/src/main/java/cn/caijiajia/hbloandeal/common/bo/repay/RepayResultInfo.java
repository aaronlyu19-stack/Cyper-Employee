package cn.caijiajia.hbloandeal.common.bo.repay;

import cn.caijiajia.hbloandeal.common.bo.ItemVo;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultInfo {

    /**
     * 包含减免明细
     * -- update by alex
     * 没有减免信息同样会展示出来金额
     */
    private List<ItemVo> repayAmountDetailItemList;

    /**
     * 不包含减免明细
     */
    private List<ItemVo> repayAmountItemList;

    private List<ItemVo> repayOrderInfoList;

    private List<ItemVo> repayWayInfoList;
}
