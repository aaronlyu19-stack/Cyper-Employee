package cn.caijiajia.feecalculator.domain.bo.context;


import cn.caijiajia.feecalculator.domain.constant.VerifyTrialEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VerifyTrialBo {

    /**
     * 验证类型
     */
    private VerifyTrialEnum trialType;

    /**
     * 验证参数
     */
    private List<Object> params;


}
