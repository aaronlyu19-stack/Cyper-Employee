package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author shehong
 * @date 2019/9/10
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnjoyPayPrePayReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    //金额
    @NotNull(message = "amount 不能为空")
    private Integer amount;

}
