package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author 郭永康
 * @date 2021-06-21
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankRateInfo {

    @ApiModelProperty("银行年化利率")
    private String rate;

}
