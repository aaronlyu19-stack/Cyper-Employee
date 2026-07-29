package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.hbloandeal.common.bo.ItemVo;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.bo
 * @date:2020/9/14
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayResultInfo {

    /**
     * 包含减免明细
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
