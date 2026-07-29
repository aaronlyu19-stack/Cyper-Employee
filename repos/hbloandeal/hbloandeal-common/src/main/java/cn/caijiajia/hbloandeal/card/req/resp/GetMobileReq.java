package cn.caijiajia.hbloandeal.card.req.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

/**
 * @author chenyeting
 */
@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetMobileReq {
    @ApiModelProperty("卡id")
    private String cardId;

    @ApiModelProperty("获取手机号的场景")
    @NotBlank(message = "场景不能为空")
    private String getMobileScene;

    @ApiModelProperty("用户Id")
    private String uid;
}
