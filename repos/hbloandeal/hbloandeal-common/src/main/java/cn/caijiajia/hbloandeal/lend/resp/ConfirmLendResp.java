package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.hbloandeal.common.bo.ItemBo;
import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.WaitingTimeInfo;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 借款提交
 *
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmLendResp {

    /**
     * 借款结果标题
     */
    private String statusTitle;

    /**
     * 借款结果描述
     */
    private String describe;

    /**
     * 借款信息条目
     */
    private List<ItemBo> itemBoList;

    /**
     * 订单编号
     */
    private String orderNo;

    private ConfirmLendNextStep nextStepInfo;

    private UsageSubScene tradeScene;

    private ConfirmInfo confirmInfo;

    @ApiModelProperty("借款结果页等待时间信息")
    public WaitingTimeInfo waitingTimeInfo;

    @ApiModelProperty("是否进入借款结果页等待页")
    private Boolean entryResultWaiting;

    @ApiModelProperty("重新签约按钮信息")
    private ResignButtonInfo resignButtonInfo;

    @ApiModelProperty("借款提交页底部话术")
    private String bottomText;

    @ApiModelProperty("借款成功后是否显示快捷支付引")
    private boolean showFastPayAlert;

    @ApiModelProperty("借款结果页协议链接")
    private String userBrPayContractUrl;
}
