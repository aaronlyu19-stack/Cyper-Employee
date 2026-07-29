package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by zengxiaojie on 2019/7/2.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayOrderBo {
    //===============================================组装参数===============================================
    /**
     * UID
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;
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

    /***
     * 账户类型
     */
    private String businessType;

    /***
     * 产品类型
     */
    private String productType;

    /***
     * 渠道
     */
    private String channel;

    /***
     * 渠道组
     */
    private String channelGroup;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 生息日
     */
    private Date firstInterestDate;

    /**
     * 传入分期的最早一起分期号
     */
    private String firstStagePlanNo;

    /**
     * 是否多期
     */
    private boolean multiRepay;

    /**
     * 是否单期
     */
    private boolean singleRepay;

    /**
     * 是否结清
     */
    private boolean clearRepay;

    /**
     * 是否提前结清
     */
    private boolean earlyClearRepay;

    /**
     * 是否已经核消
     */
    private boolean writeOff;

    /**
     * 是否docking降级，如果降级，则该订单下所有分期都不可还款
     */
    private boolean downGrading;

    /**
     * 订单状态
     */
    private String repayStatus;

    /**
     * 订单包含的逾期分期笔数
     */
    private Long exceedCnt;

    /**
     * 是否标准随借随还订单
     * Y-是
     * N-否
     */
    private String freeRepay;

    /**
     * 订单的指定分期是否存在资方还款中分期
     */
    private Boolean existFundPayingStagePlan;

    /**
     * 订单的指定分期是否存在资方已结清分期（有任意分期在资方已结清则认为存在）
     */
    private Boolean existFundPayOffStagePlan;

    /**
     * 所还分期是否存在资方未结清分期（有任意分期在资方未结清则认为存在）
     */
    private Boolean existFundNotPayOffStagePlan;

    /**
     * 是否展示APP部分还款入口，默认不展示
     */
    private boolean showAppPartRepayTag;

    //===============================================输入参数===============================================
    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 需要校验的分期计划
     */
    private List<StagePlanBo> repayPlanBoList;



    /**
     * 订单下所有分期信息，包括已结清的分期
     */
    private List<StagePlanBo> allPlanBoList;


    //===============================================输出参数===============================================
    /**
     * 置灰信息
     */
    private RefuseRepayInfoBo refuseRepayInfo;

    /**
     * 校验不通过的的还款分期
     */
    private List<RefusedRepayPlanBo> refusedRepayPlanList = new ArrayList<>();
}
