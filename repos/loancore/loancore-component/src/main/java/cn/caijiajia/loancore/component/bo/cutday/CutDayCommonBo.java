package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.dal.dao.domain.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * CutDayCommonBo
 * @author zfl
 * @date 2025/6/2 17:10
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CutDayCommonBo {

    @ApiModelProperty("机构")
    private String org;

    @ApiModelProperty("记账日")
    @NotNull
    private LocalDate bizDate;

    @ApiModelProperty("借据")
    @NotNull
    private LoanDO loanDO;

    @ApiModelProperty("分期")
    @NotBlank
    private List<TermDO> termDOList;

    @ApiModelProperty("分期扩展表")
    private List<TermExtDO> termExtDOList;

    @ApiModelProperty("子借据")
    private List<LoanDO> subLoanDos;

    @ApiModelProperty("子借据扩展表")
    private Map<String, LoanExtDO> subLoanExtDos;

    @ApiModelProperty("子期供")
    private Map<String, List<TermDO>> subTemMap;
    @ApiModelProperty("订单序列对象")
    private Map<String, LedgerSeqDO> currentLedgerSeqMap;
}
