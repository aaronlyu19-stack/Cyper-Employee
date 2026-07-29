package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 请求扣款信息
 * @description: 请求扣款信息
 * @author: wuqingwu
 * @create: 2024/10/10 16:55
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductInfoBo {

    /**
     * 扣款流水号不能为空
     */
    private String deductBizSerialNo;

    /**
     * 扣款商户号
     */
    private String deductMerchantNo;

    /**
     * 扣款方式
     */
    @NotBlank(message = "扣款方式不能为空")
    private DeductWay deductWayEnum;

    /**
     * 扣款金额
     */
    private Integer deductAmount;

    /**
     * 扣款时间
     */
    private Date deductSuccessTime;

    /**
     * 分账金额
     */
    private Integer deductShareAmount;

    /**
     * 分账方
     */
    private String deductShareSubject;

    /**
     * 支付渠道,三方支付时不能为空
     */
    private String deductChannel;

    /**
     * 扣款c策略码,小贷扣款时不能为空
     */
    private String bizCode;

    /**
     * 扣款协议渠道信息,小贷扣款时不能为空
     */
    private List<PayContractInfoBo> payContractInfos;
}
