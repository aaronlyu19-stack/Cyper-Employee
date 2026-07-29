package cn.caijiajia.channelcore.components.domain.user;
import cn.caijiajia.applycenter.common.constant.apply.ContactSourceType;
import cn.caijiajia.channelcore.constants.enums.ContactRelationEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 联系人信息对象
 * @author xiayu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("联系人信息对象")
public class UserContactInfoBO {

    /**
     * 联系人类型：一般联系人、亲密联系人、紧急联系人
     */
    @ApiModelProperty("联系人类型：一般联系人、亲密联系人、紧急联系人")
    @NotBlank(message = "联系人类型不能为空")
    private String contactType;

    /**
     * 联系人姓名
     */
    @ApiModelProperty("联系人姓名")
    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    /**
     * 联系人号码
     */
    @ApiModelProperty("联系人号码")
    @NotBlank(message = "联系人号码不能为空")
    private String contactMobile;

    /**
     * 联系人关系
     */
    @ApiModelProperty("联系人关系")
    private ContactRelationEnum contactRelation = ContactRelationEnum.USER_RELATION_OTHER;

    /**
     * 联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)
     */
    @ApiModelProperty("联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)")
    private ContactSourceType contactSourceType;

    /**
     * 联系人顺位:1，2，3，4等
     *      每个顺位联系人只能有一个为最新的；
     *      默认为99，代表其他联系人
     *      除客服和贷后不要使用默认，
     */
    @ApiModelProperty("联系人顺位:1，2，3，4等；每个顺位联系人只能有一个为最新的；默认为99，代表其他联系人（除客服和贷后不要使用默认）；")
    @Min(1)
    @NotNull
    private Byte contactOrder = 99;

    /**
     * 联系人备注
     */
    @ApiModelProperty("联系人备注")
    private String contactInfoRemark;
}
