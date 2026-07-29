package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName SettleCerServiceAb
 * @Description 结清证明公共功能抽取
 * @Author wangweiye
 * @Date 2023/8/21 15:34
 * @Version 1.0
 **/
public abstract class SettleCerServiceAbstract {


    @Autowired
    private RepayPlanService repayPlanService;

    /**
     * 获取最后一期是否是代偿
     * @param orderNos 订单号
     * @return
     */
    public List<String> getRepayPlansByLastPeriod(List<String> orderNos,String bankCode){
        List<String> clearingList = Arrays.asList(ClearingRepayLabelEnum.COMPENSATORY.getCode(), ClearingRepayLabelEnum.BUYBACK.getCode());
        return orderNos.stream().filter(orderNo -> {
            List<RepayPlanItemBo> repayPlanItemBosList = repayPlanService.listRepayPlan(orderNo, bankCode).stream().sorted(Comparator.comparing(RepayPlanItemBo::getStageNo).reversed()).limit(1).collect(Collectors.toList());
            if (repayPlanItemBosList.size() != 1) {
                throw new CjjServerException(1001, "获取最后一期代偿失败");
            }
            RepayPlanItemBo repayPlanItemBo = repayPlanItemBosList.get(0);
            return clearingList.contains(repayPlanItemBo.getActualLabel());
        }).collect(Collectors.toList());
    }
}
