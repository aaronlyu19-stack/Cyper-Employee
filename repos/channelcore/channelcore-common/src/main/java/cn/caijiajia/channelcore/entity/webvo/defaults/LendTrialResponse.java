package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class LendTrialResponse extends DefaultResponseBody {
	private static final long serialVersionUID = -8372485956258183945L;
    private String userId;
    private String uid;
    private String requestNo;
    private String bank;
    private int actualAmount;
    private int repayAmount;
    private String remark;
    private String assetBank;
    private String rateDesc;
    private List<LendTrialPlanResponse> repayPlans;
    /** 资方所在区域 **/
    private List<String> bankAreas;
    /** 年化利率 **/
    private BigDecimal customerIRR;
    private Integer warrantyFee;
    private Integer principal;
    private Integer fee;
    //总分期
    private Integer totalStage;

    /**
     * 渠道权益
     */
    private EquityLendTrialVO equityLendTrialInfo;

    /**
     * 总AMC费
     */
    private Integer totalAmcFee;

}
