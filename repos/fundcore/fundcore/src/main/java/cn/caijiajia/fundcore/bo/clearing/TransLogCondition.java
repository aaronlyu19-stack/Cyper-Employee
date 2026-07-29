package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TransLogCondition {

    private String stageOrderNo;

    private String bank;

    private Integer beginStage;

    private Integer endStage;
}
