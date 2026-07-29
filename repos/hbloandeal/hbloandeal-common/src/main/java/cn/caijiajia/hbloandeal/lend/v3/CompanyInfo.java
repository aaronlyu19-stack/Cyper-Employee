package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 收入信息
 *
 * @author gyk
 * @date 2021/05/19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyInfo {

    @ApiModelProperty("标题")
    private String companyKey;

    @ApiModelProperty("默认展示文案")
    private String defaultDesc;

}
