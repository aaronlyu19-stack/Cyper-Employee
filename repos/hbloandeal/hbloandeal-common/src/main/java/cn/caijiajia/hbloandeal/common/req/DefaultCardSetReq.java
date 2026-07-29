package cn.caijiajia.hbloandeal.common.req;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.req
 * @BelongsProject: hbloandeal
 * @Description：对该类的描述（该类的功能）
 * @date 6/25/23 6:06 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardSetReq {

    @NotBlank(message = "defaultCardType 不能为空")
    @ApiModelProperty("设置默认卡类型")
    private String defaultCardType;

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("银行卡ID,cardId")
    @NotBlank(message = "cardId不能为空")
    private String cardId;

    @ApiModelProperty("资金方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;
}
