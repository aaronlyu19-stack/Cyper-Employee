package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 账户全信息
 *
 * @author: wuqingwu
 * @create: 2025/05/20 16:39
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户信息对象")
public class AccountFullInfoResp{

    @ApiModelProperty("账户内部编号")
    private String accountId;

    @ApiModelProperty("账户主体")
    private String accountSubject;

    @ApiModelProperty("账户名称")
    private String accountName;

    @ApiModelProperty("账户角色")
    private String accountRole;

    @ApiModelProperty("渠道账户编号")
    private String channelAccountNo;

    @ApiModelProperty("渠道会员号")
    private String channelMemberNo;

    @ApiModelProperty("账户状态")
    private String accountStatus;

    @ApiModelProperty("账户启用/禁用标识")
    private String accountEnabled;

    @ApiModelProperty("审批工单号")
    private String workOrderNo;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新时间")
    private Date updateAt;

    @ApiModelProperty("创建时间")
    private Date createAt;

    @ApiModelProperty("文件信息")
    private List<AccountFileVo> accountFileVoList;

    @ApiModelProperty("资料信息")
    private AccountDetailVo accountDetailVo;
}
