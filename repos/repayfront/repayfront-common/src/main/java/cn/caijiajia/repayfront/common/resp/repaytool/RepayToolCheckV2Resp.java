package cn.caijiajia.repayfront.common.resp.repaytool;

import cn.caijiajia.repayfront.common.vo.RepayToolV2Vo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/06/07 13:41
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款工具检查响应")
public class RepayToolCheckV2Resp {

    @ApiModelProperty(name = "错误码")
    private Integer errorCode;

    @ApiModelProperty(name = "错误描述")
    private String errorMsg;

    @ApiModelProperty(name = "推荐支付方式是否收起")
    private Boolean recommendSetFold;

    @ApiModelProperty(name = "其他支付方式是否收起")
    private Boolean otherSetFold;

    @ApiModelProperty(name = "支付方式列表")
    private List<RepayToolV2Vo> repayToolVoList;


}
