package cn.caijiajia.loancore.component.bo.buyback;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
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
 * @date 2025/8/19 6:23 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BuybackIncomeBO {
    @ApiModelProperty("记账日")
    @NotNull
    private LocalDate bizDate;

    @ApiModelProperty("借据")
    @NotBlank
    private LoanDO loanDO;

    @ApiModelProperty("分期")
    @NotBlank
    private List<TermDO> termDOList;

    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;


}
