package cn.caijiajia.fundcore.bo.condition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRepayPlanCondition {

    private String stageOrderNo;

    private List<Integer> stageNoList;

    private String fund;

}
