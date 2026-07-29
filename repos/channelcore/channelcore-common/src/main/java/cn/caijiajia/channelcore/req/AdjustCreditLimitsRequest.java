package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.constants.enums.EventTypeEnum;
import cn.caijiajia.channelcore.vo.AccountBalanceDetailVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 17:27
 */
@Getter
@Setter
public class AdjustCreditLimitsRequest {


    @ApiModelProperty("小贷uid")
    @NotBlank(message = "小贷uid不能为空")
    private String uid;


    /**
     * 业务流水号
     */
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerial;


    /**
     * 事件类型 (LIMIT_OPEN, LIMIT_CHANGE, LIMIT_SYNC, LEND_TRY, LEND_CONFIRM, LEND_CANCEL, LEND_REVERSE, REPAY, REPAY_REVERSE, REFUND, LIMIT_EXPIRE, LIMIT_INVALID, MANE_REFRESH)
     */
    @NotNull(message = "事件类型不能为空")
    private EventTypeEnum eventType;

    /**
     * 额度明细
     */
    @ApiModelProperty("额度明细对象")
    @NotEmpty(message = "额度明细对象非空")
    @Valid
    private List<AccountBalanceDetailVO> accountBalanceDetailList;
}
