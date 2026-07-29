package cn.caijiajia.paymentengine.wrapper.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 用户信息
 *
 * @author: wuqingwu
 * @create: 2025/03/20 14:13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoBO {
    @ApiModelProperty("用户ID")
    private String uid;
    @ApiModelProperty("客户ID")
    private String customerNo;
    @ApiModelProperty("客户姓名")
    private String name;
    @ApiModelProperty("客户证件号码")
    private String certificateNo;
    @ApiModelProperty("客户民族")
    private String nation;
    @ApiModelProperty("客户出生日期")
    private String birthday;
    @ApiModelProperty("客户籍贯")
    private String birthPlace;
    @ApiModelProperty("身份证地址")
    private String identificationAddress;
    @ApiModelProperty("客户证件有效开始日期")
    private String certificateValidFrom;
    @ApiModelProperty("客户证件结束日期")
    private String certificateValidTo;
    @ApiModelProperty("发证机关")
    private String issueGroup;
    @ApiModelProperty("最新联系手机，首次记录为注册手机")
    private String latestMobile;
    @ApiModelProperty("是否实名")
    private Boolean realname;
    @ApiModelProperty("客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）")
    private String status;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
