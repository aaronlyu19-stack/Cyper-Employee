package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.loan.common.dto.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.DeductChannelEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * Created by huchaofeng on 2017/5/17.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RepayBo {
    private List<String> stagePlanNoList;
    private UserApplyInfo user;
    private Integer totalRepayAmount;
    private DeductTypeEnum deductTypeEnum;
    private String operator;
    private StageOrderInfoResp stageOrder;
    private DeductChannelEnum channel;
    private CardBo deductDebitCard;
    private String result;  //微信支付结果
    private String lockSerial;  //微信支付：分期计划锁
    private String bizSerial; //微信支付：业务序列号
    private Boolean repayAll;
    private String bank;

    private List<StagePlanResp> stagePlanList;

    private Integer checkRepayAmount;
    private Integer checkEarlySettleUpFee;
    private PreRepayResp preRepayResp;

    private String parentTransLogId;

    //微信还款入账渠道
    private String subAppPayChannel;

    private Date repayDate;
}


