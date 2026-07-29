package cn.caijiajia.customercenter.base.req.customer.contact;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 客户信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactForm {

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
