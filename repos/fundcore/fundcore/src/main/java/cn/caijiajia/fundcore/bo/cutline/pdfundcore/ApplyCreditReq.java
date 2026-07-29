package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;

/**
 * 断直连授信申请参数
 *
 * @author admin
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyCreditReq {

    /**
     * 放款资方
     */
    private String fund;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 用户 ID
     */
    private String uid;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 业务流流水号
     */
    private String bizSerial;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 申请流水号
     */
    private String applyNo;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 对客年利率
     */
    private BigDecimal annualFeeRate;

    /**
     * 借款用途
     */
    private String loanUse;

    /**
     * 扩展字段
     */
    private JSONObject extField;

    /**
     * 取数
     */
    private JSONObject obtainData;

}
