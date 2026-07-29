package cn.caijiajia.repayfront.audit.dto.repay.input;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
public class RepayAuditElementInfo {

    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 还款成分编号，取：
     * stageOrderNo
     * billNo
     */
    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;
}
