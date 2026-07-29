package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <pre>
 * 进件审核业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SyncLendResultBO {

    /**
     * 内部放款流水号
     */
    private String lendSerial;

    /**
     * 用户Id
     */
    private String uid;

    /**
     * 渠道用户Id
     */
    private String cuid;

    /**
     * 渠道
     */
    private String channel;
    /**
     * 错误码
     */
    private String errorCode;
    /**
     * 错误信息
     */
    private String reason;
    /**
     * 借款状态
     */
    private LendStatus lendStatus;


    /**
     * 反担保实体信息
     */
    @ApiModelProperty(value = "反担保实体信息")
    private String reverseGuaranteeEntity;

    /**
     * 合作实体信息：如 SJKJ
     */
    @ApiModelProperty(value = "合作实体信息：如 SJKJ")
    private String collaborativeEntity;


    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;

    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;

    @ApiModelProperty(value = "借款用途说明")
    private String lendPurpose;

    @ApiModelProperty(value = "融担金额比例（百分制精确小数）")
    private BigDecimal guaranteeRatio;

    @ApiModelProperty(value = "资方利率（百分制精确小数）")
    private BigDecimal fundInterestRate;
    
    /**
     * 同步响应码
     */
    private int respCode;

    /**
     * 同步失败原因
     */
    private String respMsg;
}
