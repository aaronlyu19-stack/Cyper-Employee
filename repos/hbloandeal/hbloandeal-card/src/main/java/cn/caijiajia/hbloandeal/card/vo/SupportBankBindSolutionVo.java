package cn.caijiajia.hbloandeal.card.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 功能描述：绑卡解决方案支持文案
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/11/01 5:38 下午
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportBankBindSolutionVo {

    @ApiModelProperty("失败原因，从字典获取")
    private String failedMessage;

    @ApiModelProperty("解决方案对应图片地址")
    private String solution;

}
