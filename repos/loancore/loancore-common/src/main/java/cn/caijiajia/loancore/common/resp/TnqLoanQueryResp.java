package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 借据查询响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借据查询响应对象")
@Accessors(chain = true)
public class TnqLoanQueryResp extends BaseResp {

    @ApiModelProperty(value = "借据数量")
    @JsonProperty
    private Integer loanCount;

    @ApiModelProperty(value = "借据列表", position = 6)
    @JsonProperty
    private List<LoanItem> loanList;

}
