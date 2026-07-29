
package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 信贷账户开户响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@Accessors(chain = true)
@ApiModel("信贷账户开户响应对象")
public class AccountOpenResp extends BaseResp {


    @ApiModelProperty(value = "信贷账户号")
    @JsonProperty
    private String accountNo;

}
