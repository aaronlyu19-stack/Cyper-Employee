package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FailOrderConfig {

    private Integer batchSize = 20;

    private Integer workOrderEffectDays = 5;
}
