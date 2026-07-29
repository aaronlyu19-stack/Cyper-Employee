package cn.caijiajia.customercenter.base.resp.customer;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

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
public class CustomerContactDto {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;

    /**
     * 客户ID
     */
    @ApiModelProperty("客户ID")
    private String customerNo;

    /**
     * 渠道: APP、小程序等还呗的渠道对应的是SELF；API渠道对应的是API的渠道名称，大写，不携带API_
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 联系人类型：一般联系人、亲密联系人、紧急联系人
     */
    @ApiModelProperty("联系人类型：一般联系人、亲密联系人、紧急联系人")
    private String contactType;

    /**
     * 联系人姓名
     */
    @ApiModelProperty("联系人姓名")
    private String contactName;

    /**
     * 联系人号码
     */
    @ApiModelProperty("联系人号码")
    private String contactMobile;

    /**
     * 联系人关系
     */
    @ApiModelProperty("联系人关系")
    private ContactRelationEnum contactRelation;

    /**
     * 联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)
     */
    @ApiModelProperty("联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)")
    private String contactSourceType;

    /**
     * 联系人顺位:1，2，3，4等
     */
    @ApiModelProperty("联系人顺位:1，2，3，4")
    private Byte contactOrder;


    @ApiModelProperty("来源业务流")
    private String contactSourceBizSerialNo;

    @ApiModelProperty("来源场景")
    private String contactSource;

    /**
     * 联系人是否有效，例如是否能正常触达
     */
    @ApiModelProperty("是否最新,联系人状态，消息事件中缺失该字段")
    private Boolean isValid;

    @ApiModelProperty("创建时间，消息事件中缺失该字段")
    private Date createdAt;

    @ApiModelProperty("更新时间，消息事件中缺失该字段")
    private Date updatedAt;
}
