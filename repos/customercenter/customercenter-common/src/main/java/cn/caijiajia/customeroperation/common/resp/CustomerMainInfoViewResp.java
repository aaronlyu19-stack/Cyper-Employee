package cn.caijiajia.customeroperation.common.resp;

import cn.caijiajia.customeroperation.common.resp.view.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 功能描述：客户信息视图响应
 *
 * @author 刘豪
 * @date 2024/6/20 20:04
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerMainInfoViewResp {
    @ApiModelProperty("UID")
    private String uid;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("手机号")
    private String mobile;
    @ApiModelProperty("实名状态")
    private String realname;
    @ApiModelProperty("客户状态")
    private String status;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("实名时间")
    private Date realnameTime;
    @ApiModelProperty("历史被经营渠道")
    private String channelListStr;
    @ApiModelProperty("渠道")
    private List<String> channels;
    @ApiModelProperty("职业描述")
    private String professionCode;
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;
    @ApiModelProperty("学历")
    private String academic;
    @ApiModelProperty("工作单位")
    private String workCompany;
    @ApiModelProperty("收入下限，单位元")
    private Integer incomeLowerLimit;
    @ApiModelProperty("收入上限，单位元")
    private Integer incomeUpperLimit;
    @ApiModelProperty("收入")
    private String income;
    @ApiModelProperty("邮箱账号")
    private String email;
    @ApiModelProperty("证件地址")
    private String identificationAddress;
    @ApiModelProperty("居住地址")
    private String residenceAddress;
    @ApiModelProperty("最新联系地址，首次记录为申请地址")
    private String latestDetailAddress;
    @ApiModelProperty("居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他")
    private String residenceStatus;
    @ApiModelProperty("客户九要素信息")
    private List<CommonLabelData> basicInfo;
    @ApiModelProperty("客户证件信息")
    private CustomerIdCardViewVo idCardInfo;
    @ApiModelProperty("客户基本信息")
    private List<CustomerMainInfoViewVo> channelInfo;
    @ApiModelProperty("卡基本信息")
    private List<CustomerCardViewVo> cardInfo;
    @ApiModelProperty("地址基本信息")
    private List<CustomerAddressViewVo> addressInfo;
    @ApiModelProperty("联系人基本信息")
    private List<CustomerContactViewVo> contactInfo;

}
