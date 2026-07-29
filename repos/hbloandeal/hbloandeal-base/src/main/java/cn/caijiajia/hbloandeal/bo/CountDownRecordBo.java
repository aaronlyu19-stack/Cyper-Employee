package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 倒计时埋点对象
 *
 * @author sjh
 * @date 2021/12/15 10:40 AM
 */
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CountDownRecordBo {
    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("曝光位置")
    private String scene;

    @ApiModelProperty("点击行为")
    private String clickbehavior;

    @ApiModelProperty("生命周期")
    private String loanlifetoken;

    @ApiModelProperty("业务类型")
    private String biztype;

    @ApiModelProperty("唯一流水")
    private String bizserial;

    @ApiModelProperty("因补充资料不展示倒计时弹窗")
    private List<String> notshowdatalist;

    @ApiModelProperty("创建时间")
    private String createdat;
}
