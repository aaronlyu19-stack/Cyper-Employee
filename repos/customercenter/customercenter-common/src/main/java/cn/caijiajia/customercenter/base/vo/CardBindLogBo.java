package cn.caijiajia.customercenter.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 卡绑定/解绑记录数据
 *
 * @author 黄昊
 * @date 2024/5/1 2:26 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindLogBo {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("变更类型")
    private String changeType;

    @ApiModelProperty("变更渠道")
    private String changeChannel;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("创建时间")
    private Date createdAt;


}
