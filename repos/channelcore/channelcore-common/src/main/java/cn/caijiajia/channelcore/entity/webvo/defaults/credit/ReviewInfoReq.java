package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("大额贷推广主任审核信息")
public class ReviewInfoReq {

    @ApiModelProperty("主任核实意见 PASSED(审核通过), REJECTED(审核拒绝), HOLD(审核驳回)")
    private String reviewStatus;

    @ApiModelProperty("审核案件标注类型 NORMAL(正常件),L00(废件),L88(风险件)")
    private String reviewTaggedType;

    @ApiModelProperty("主任备注信息")
    private String reviewMemo;

    @ApiModelProperty("需补件项 在审核驳回时会有值 INTERVIEW(面签),WORK(工作证明),BANK_STATEMENT(银行流水),PERSONAL_CREDIT(个人征信),HOUSE_PROPERTY(房产证明),INCOME(收入证明),RELATION(关系证明),COOPERATE_LICENSE(企业证照),BUSINESS_SITE(经营场所)")
    private List<String> supplementOptions;

    @ApiModelProperty("主任审核时间")
    private Date reviewedAt;

}
