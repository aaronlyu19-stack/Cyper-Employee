package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.domain.CreditInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRepayPlanBo {

    /**
     * 身份证号
     */
    private String idNo;
    /**
     * 授信信息
     */
    private CreditInfo creditInfo;
    /**
     * 授信号
     */
    private String creditNo;

    /**
     * 资方
     */
    private String bank;

    /**
     * stage_order 订单号
     */
    private String stageOrderNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 资金方用户id  (openId)
     */
    private String bankAccountNo;

    /**
     * accessToken
     */
    private String token;

    /**
     * 申请号
     */
    private String applyNo;

    private String transSerial;
    /**
     * 扩展数据
     */
    Map dataJson;

}
