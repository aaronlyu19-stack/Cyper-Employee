package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.dal.dao.domain.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/13 4:24 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AcctingBO extends CutDayCommonBo{


    @ApiModelProperty("借据扩展信息")
    private LoanExtDO loanExtDO;

    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    @ApiModelProperty("事件账务码映射")
    private LoanEventMappingConfig loanEventMappingConfig;

}
