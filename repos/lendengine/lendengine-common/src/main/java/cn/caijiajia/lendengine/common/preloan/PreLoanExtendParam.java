package cn.caijiajia.lendengine.common.preloan;

import cn.caijiajia.card.common.resp.CardVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 预借款放款扩展信息
 *
 * @author: 郭永康
 * @date 2024-04-22 16:34
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanExtendParam {
    // 用户唯一标识
    private String uid;

    // 借款金额
    private Integer principle;

    // 流水号
    private String bizSerial;

    // 业务类型
    private String businessType;

    // 优惠券ID
    private String couponId;

    // 设备号
    private String cjjId;

    // 分期
    private Integer stage;

    // 借款类型
    private String lendType;

    // 借款生命周期
    private String loanLifeToken;

    // 用户职业信息
    private Map<String,String> userProfessionMap;

    // 公司信息
    private String company;

    // 用户收入信息
    private Map<String,String> income;

    // 婚姻状况信息
    private Map<String,String> marriageStatus;

    // 还款方式类型
    private String repayWayType;

    // 流程标志
    private Integer processFlag;

    // 借款用途
    private String lendUse;

    // 信用卡信息
    private CardVo creditCard;

    // 借记卡信息
    private CardVo debitCard;

    // 资金断直连模式
    private String fundLendMode;

    //借款所在地
    private String lendLocationLabel;
}


