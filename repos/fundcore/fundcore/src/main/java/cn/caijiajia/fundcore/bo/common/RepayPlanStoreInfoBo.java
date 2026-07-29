package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 还款计划落库信息参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:30
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class RepayPlanStoreInfoBo implements IBankAware {

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;


    /**
     * 放款申请时的日期
     */
    private Date loanApplyDate;

    /**
     * 放款申请流水号
     */
    private String applyNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 取数参数
     */
    private JSONObject dataJson;

    /**
     * 资方实际放款日期
     */
    private Date actualLendDt;

    private LendForm lendForm;

    /**
     * 授信编号
     */
    private String creditNo;

    /**
     * 合同编号
     */
    private String contractNo;


    /**
     * 还款计划
     */
    private List<StagePlanBo> repayPlans;

    /**
     * 资金方用户id  (openId)
     */
    private String bankAccountNo;

    /**
     * 资金方订单号
     */
    private String fundOrderNo;
}
