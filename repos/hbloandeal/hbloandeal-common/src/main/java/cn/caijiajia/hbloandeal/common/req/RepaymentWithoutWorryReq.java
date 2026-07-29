package cn.caijiajia.hbloandeal.common.req;


import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentWithoutWorryReq {

    @NotEmpty(message = "uid can not be null !")
    private String uid;

    @NotNull(message = "lendAmount can not be null !")
    private Integer lendAmount;

    @NotNull(message = "lendStage can not be null !")
    private Integer lendStage;

    @NotEmpty(message = "lendCardId can not be null !")
    private String lendCardId;

    private LendTagEnum lendTagEnum;
}
