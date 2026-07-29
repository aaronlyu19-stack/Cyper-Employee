package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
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
 * @date 2024/11/8 10:32 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OutAccountBO extends  CutDayCommonBo{


    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    @ApiModelProperty("事件账务码映射")
    private LoanEventMappingConfig loanEventMappingConfig;
}

