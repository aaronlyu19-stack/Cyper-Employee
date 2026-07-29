package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/25 2:03 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PenaltyBO extends  CutDayCommonBo{


    @ApiModelProperty("罚息相关配置")
    private PenaltyConfig penaltyConfig;

    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
