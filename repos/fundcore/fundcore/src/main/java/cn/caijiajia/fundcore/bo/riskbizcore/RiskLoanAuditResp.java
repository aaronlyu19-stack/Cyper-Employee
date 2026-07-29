package cn.caijiajia.fundcore.bo.riskbizcore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * riskbizcore查询贷中审核信息
 *
 * @author 黄士民
 * @date 2024/9/4 14:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RiskLoanAuditResp {

    /**
     * 审核状态
     */
    private String orderNo;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 审核状态：
     * 状态
     * AUDIT("审核中"),
     * PASS( "通过"),
     * REJECT( "拒绝"),
     * SUCC("成功"),
     * FAIL("失败"),
     * MANUAL("进入人工");
     */
    private String status;
    /**
     * 查询主体列表
     * XIAODAI:小贷
     * ZHONGHEXIN：中禾信
     */
    private List<String> subjectCodes;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 申请时间
     */
    private Date applyAt;
    /**
     * 账户类型
     */
    private String businessType;
    /**
     * 借款金额
     */
    private Integer amount;
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 审核完成时间
     */
    private Date finishAt;

}
