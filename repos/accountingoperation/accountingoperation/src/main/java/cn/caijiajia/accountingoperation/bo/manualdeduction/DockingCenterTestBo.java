package cn.caijiajia.accountingoperation.bo.manualdeduction;

import lombok.*;

import java.util.List;

/**
 * date 2019/10/11
 * time 下午5:34
 *
 * @author lilongsheng
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DockingCenterTestBo {
    private String orderNo;

    private Integer targetAmount;

    private Integer deductAmount;

    private List<String> stagePlanNos;
}
