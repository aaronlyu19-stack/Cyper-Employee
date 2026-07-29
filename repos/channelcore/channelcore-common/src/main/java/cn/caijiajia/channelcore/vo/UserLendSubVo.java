//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@ApiModel("借款子订单信息")
public class UserLendSubVo {
    /**
     * 联合贷出资方
     */
    @NotBlank(message = "子资金包不能为空")
    private String subAssetId;
    /**
     * 联合贷出资金额
     */
    @NotNull(message = "出资金额不能为空")
    @Min(value = 1,message = "出资金额必须大于0")
    private Integer principal;

    /**
     * 是否主资金包
     */
    private Boolean leadBank;
}
