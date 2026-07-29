package cn.caijiajia.loancore.component.bo.cutday;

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
 * @date 2024/10/25 2:03 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompensateBO {
    @ApiModelProperty("记账日")
    @NotNull
    private LocalDate bizDate;

    @ApiModelProperty("借据")
    private LoanDO loanDO;

    @ApiModelProperty("分期")
    @NotBlank
    private List<TermDO> termDOList;

    @ApiModelProperty("子借据")
    private List<LoanDO> subLoanDos;

    @ApiModelProperty("子分期")
    private Map<String, List<TermDO>> subTemMap;

    @ApiModelProperty("代偿配置")
    private CompensateConfig compensateConfig;
}
