package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款试算-放款机构
 *
 * @author 郭永康
 * @date 2024-07-09 21:25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendBankDto {

    @ApiModelProperty("标题")
    private String key;

    @ApiModelProperty("机构名称")
    private String value;

}
