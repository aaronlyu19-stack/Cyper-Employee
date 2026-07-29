package cn.caijiajia.repayengine.service.income.repository.dto.billextend;

import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeBillIncomeComponent {

    /**
     * 分期入账明细
     */
    @NotEmpty(message = "stagePlanList 不能为空")
    private List<IncomeBill.StagePlanIncomeComponent> stagePlanList;

}
