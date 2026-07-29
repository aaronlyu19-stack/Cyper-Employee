package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 溢缴款管控操作
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverFlowControlReq {

    @NotEmpty(message="网银流水不能为空")
    private List<String> bankSerials;

    @NotNull(message="管控类型不能为空")
    private String controlType;

    /**
     * 管控有效期
     */
    private Date effectDate;

    /**
     * 管控有效天数
     */
    private Integer effectDay;

    /**
     * 异常描述
     */
    private String desc;

    /**
     * 操作人
     */
    @NotEmpty(message="操作人不能为空")
    private String operator;

}
