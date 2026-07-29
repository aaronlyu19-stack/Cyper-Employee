package cn.caijiajia.customercenter.base.resp.customer;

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
public class CustomerWorkDto {
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;
    /**
     * 就业状况：11：国家公务员 13：专业技术人员 17：职员 21：企业管理人员 24：工人 27：农民 31：学生 37：现役军人 51：自由职业者 54：个体经营者 70：无业人员 80：退（离）休人员 90：其他 91：在职 99：未知
     */
    @ApiModelProperty("就业状况")
    private String workStatus;
    /**
     * 工作单位名称
     */
    @ApiModelProperty("工作单位名称")
    private String workCompanyName;
    /**
     * 单位所属行业
     */
    @ApiModelProperty("单位所属行业")
    private String professionType;
    /**
     * 工作单位所在地
     */
    @ApiModelProperty("工作单位所在地")
    private String workAddress;
    /**
     * 工作单位邮编
     */
    @ApiModelProperty("工作单位邮编")
    private String postCode;
    /**
     * 工作电话
     */
    @ApiModelProperty("工作电话")
    private String mobile;
    /**
     * 职称
     */
    @ApiModelProperty("职称")
    private String position;
    /**
     * 担任职务
     */
    @ApiModelProperty("担任职务")
    private String duty;
    /**
     * 工作开始日期
     */
    @ApiModelProperty("担任职务")
    private Date workFrom;
    /**
     * 工作更新日期
     */
    @ApiModelProperty("工作更新日期")
    private Date workTo;

}
