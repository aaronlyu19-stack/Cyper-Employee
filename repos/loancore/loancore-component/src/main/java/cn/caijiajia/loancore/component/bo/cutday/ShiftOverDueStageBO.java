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
 * @date 2024/10/25 11:30 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ShiftOverDueStageBO extends  CutDayCommonBo{

    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
