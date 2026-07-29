package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultButton;
import cn.caijiajia.hbloandeal.repay.bo.PendingRepayResultInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.resp
 * @date:2020/11/24
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultResp {

    private String status;

    private String failCause;

    private String describe;

    /**
     * "是否线下还款"
     */
    private Boolean displayReserve;

    private EarlySettleResultBanner repayResultSuccessBannerInfo;

    private PendingRepayResultInfo repayResultSuccessInfo;

    private String repayResult;

    private String repayLogId;

    private List<RepayResultButton> buttonInfo;

    /**
     * 中间提示部分处理
     * {
     *     "tip": "当前额度为<span style='color: #FF6B17;'>10000</span>元 ",
     *     "description": "您可以再次发起借款",
     *     "buttons": [
     *         {
     *             "text": "继续还款",
     *             "jumpUrl": "http: //c.sit.lattebank.com/loanweb/repayment/v2/index?repaymentType=SEVEN_DAY&titleBarHidden=1&surveyPageId=repayment_index"
     *         }
     *     ]
     * }
     */
    private TipBarComponent tipBarComponent;

    @ApiModelProperty("轻重类型")
    private String accountType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("是否可以发起极速借款")
    private Boolean startConvenientSwitch;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TipBarComponent {

        /**
         * 提示话术
         */
        private String tip;

        /**
         * 描述
         */
        private String description;

        /**
         * 按钮
         */
        private List<RepayResultButton> buttons;
    }
}
