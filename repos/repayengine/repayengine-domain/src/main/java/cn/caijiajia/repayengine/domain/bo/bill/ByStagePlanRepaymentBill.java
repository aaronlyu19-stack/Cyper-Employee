package cn.caijiajia.repayengine.domain.bo.bill;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import com.google.common.collect.Maps;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author limingliang
 * @date 2018/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class ByStagePlanRepaymentBill extends BaseRepaymentBill {



    public static ByStagePlanRepaymentBill create(List<ByStagePlanRepaymentBill> list) {
        ByStagePlanRepaymentBill repaymentBill = new ByStagePlanRepaymentBill();
        list.add(repaymentBill);
        repaymentBill.setStageOrderItemMap(Maps.newHashMap());
        return repaymentBill;
    }

}
