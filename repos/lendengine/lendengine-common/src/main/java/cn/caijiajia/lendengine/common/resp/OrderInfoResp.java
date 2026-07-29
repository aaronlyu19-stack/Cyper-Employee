package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 功能: 借款订单信息
 *
 * @author 刘豪
 * @date 2025/2/24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderInfoResp {
    /**
     * 分期数
     */
    private Integer stage;


    /**
     * 放款金额
     */
    private Integer lendAmount;


    private BigDecimal lnRate;

    /**
     * 借款利率
     */
    private BigDecimal annualFeeRate;

    /**
     * 申请来源：h5,app,外呼等
     *
     * @see {@link cn.caijiajia.lendengine.common.constant.LendSourceCode}
     */
    private String lendSource;

    /**
     * 申请状态
     */
    private String applyStatus;

    /**
     * uid
     */
    private String uid;
    /**
     * 业务主键
     */
    private String bizSerial;

    /**
     * 借款卡
     */
    private String lendCardNo;


    private String lendCardReservedPhone;
    private String repayCardNo;
    private String repayCardReservedPhone;
    /**
     * 借款订单
     */
    private String stageOrderNo;

    /**
     * 借款用途
     */
    private String comUseType;

    /**
     * 更新时间
     */
    private Date auditTime;

}
