package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Created by zengxiaojie on 2019/7/2.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanBo {

    /**
     * 资金方
     */
    private String assetBank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 资产标识
     */
    private String assetKey;

    /**
     * 资产属性：重资产/轻资产
     */
    private String assetsAttribute;

    /**
     * 资金配置中心置灰规则
     */
    private RepayRuleBo repayRule;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 总期数
     */
    private Integer stageTotal;


    /**
     * 用户实际还款总金额(当前分期)
     */
    private Integer repayAmount;

    /**
     * 用户实际还款后剩余总金额
     */
    private Integer leftAmountAfterRepay;
    /**
     * 用户实际还款后剩余本金
     */
    private Integer leftPrincipalAfterRepay;


    //======================还款成分（变动）明细========================
    /**
     * 本次还款本金
     */
    private Integer principal;

    /**
     * 本次还款利息
     */
    private Integer fee;

    /**
     * 本次还款提前结清手续
     */
    private Integer earlySettleFee;

    /**
     * 本次还款保费
     */
    private Integer warrantyFee;

    /**
     * 本次还款保费（内部）
     */
    private Integer warrantyFeeIn;
    /**
     * 本次还款保费（外部）
     */
    private Integer warrantyFeeOut;

    /**
     * 试算后得到的总待还金额
     */
    private Integer leftAmount;


    /**
     * 分期状态
     */
    private String status;

    /**
     * 应还日期
     */
    private Date repaymentDate;


    /**
     * 该分期前一期的应还日期
     * 如当前为第一期,则为（当前应还日期 减 一个月的日期）
     */
    private Date beforePlanRepaymentDate;

    /**
     * 生息日
     */
    private Date firstInterestDate;

    /**
     * 是否是最后一期
     */
    private boolean lastStage;

    /**
     * 是否提前部分还款，默认false
     * 1、还款当日小于应还款日  true，不关心金额
     * 2、还款日当日，还款金额不等于应还金额 true
     */
    private boolean earlyPartRepay;

    /**
     * 产品类型
     */
    private String productType;

    /**
     * 分期计划应还款日 与 当前日期相差的天数(应还款日 - 当前日期)
     */
    private Integer days;

    /**
     * 逾期笔数
     */
    private Long exceedCnt;

    /**
     * 分期对资是否已结清，默认未结清
     */
    private boolean fundPayOff;

    /**
     * 是否展示APP部分还款入口，默认不展示
     */
    private boolean showAppPartRepayTag;

    /**
     * 传入分期的第一期
     */
    private String inputFirstStagePlanNo;

    /**
     * 该订单传入分期总数
     */
    private int inputStagePlanTotal;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 本次还款前是否已提前还款(包括部分和全额)
     */
    private Boolean hasEarlyRepay;

}
