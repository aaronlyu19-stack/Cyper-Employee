package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 代偿/回购消息体
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompensateMsgBo {
    /**
     * 用户id
     */
    private String uid;

    /**
     * 产品code
     */
    private String productCd;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 本次代偿/回购本金
     */
    private Integer compensatePrincipal;

    /**
     * 是否联合贷
     */
    private Indicator isJointLoan;

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 子借据代偿信息
     */
    private List<SubCompensateMsgBO> subCompensateMsgBOList;

    /**
     * 交易流水号，使用场景：幂等
     */
    private String transSerial;

    /**
     * 发生时间
     */
    private Date occurAt;
}