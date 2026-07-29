package cn.caijiajia.lendengine.service.lend.v4.dto.bo;

import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;

/**
 * @author limingliang
 */
@Data
public class LendRiskBlockOutputForLendMatch extends LendRiskBlockCommonOutput {

    /**
     * 管制码禁申天数
     */
    @ApiModelProperty(value = "管制码禁申天数", required = false)
    private Integer rbDays;

    /**
     * 管制码已禁天数
     */
    @ApiModelProperty(value = "管制码已禁天数", required = false)
    private Integer rbEdDays;

    /**
     * 禁申解除日期
     */
    @ApiModelProperty(value = "管制码禁申解除日期", required = false)
    private String rbDeregulationDate;

    public static LendRiskBlockOutputForLendMatch defaultPass() {
        LendRiskBlockOutputForLendMatch output = new LendRiskBlockOutputForLendMatch();
        output.setRiskBlockType(LendRiskBlockType.PASS);
        output.setExecutionItemV2List(new ArrayList<>());
        return output;
    }
}
