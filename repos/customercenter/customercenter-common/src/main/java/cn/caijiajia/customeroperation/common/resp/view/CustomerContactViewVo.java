package cn.caijiajia.customeroperation.common.resp.view;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 功能: 客户联系人信息视图响应
 *
 * @author 刘豪
 * @date 2025/12/4
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactViewVo {
    /**
     * 渠道: APP、小程序等还呗的渠道对应的是SELF；API渠道对应的是API的渠道名称，大写，不携带API_
     */
    @ApiModelProperty("渠道")
    private String channel;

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
     * 联系人类型：一般联系人、亲密联系人、紧急联系人
     */
    @ApiModelProperty("联系人类型：一般联系人、亲密联系人、紧急联系人")
    private String contactType;


    /**
     * 联系人关系
     */
    @ApiModelProperty("联系人关系")
    private String contactRelation;


    /**
     * 联系人顺位:1，2，3，4等
     */
    @ApiModelProperty("联系人顺位:1，2，3，4")
    private Byte contactOrder;

    /**
     * 联系人是否有效，例如是否能正常触达
     */
    @ApiModelProperty("是否当前渠道最新")
    private String isValid;

    @ApiModelProperty("来源业务流")
    private String contactSourceBizSerialNo;

    @ApiModelProperty("来源场景")
    private String contactSource;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
