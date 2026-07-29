package cn.caijiajia.channelcore.components.domain.lend;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 借款试算对象.
 */
@Getter
@Setter
@ApiModel("借款试算对象")
public class LendTrialBo extends BaseInfoBo {
    /**
     * 请求流水号
     */
    private String reqSerial;

    /**
     * 小贷uid
     */
    private String uid;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 金融产品
     */
    private String productCd;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 分期
     */
    private Integer stage;

    /**
     * 借款时间
     */
    private Date lendDate;

    /**
     * 放款周期
     */
    private Integer cycleIntervalValue;

    /**
     * 客户风险定价(从pricing获取)
     */
    private BigDecimal lendFeeRate;

    /**
     * 首期还款日
     */
    private Date firstRepaymentDate;

    /**
     * 还款方式
     */
    private String repayMethod;

    /**
     * 试算结果
     */
    private TrialStageOrderVO trialStageOrderVO;

    @ApiModelProperty("是否联合贷")
    private Indicator jointLoan;

}


