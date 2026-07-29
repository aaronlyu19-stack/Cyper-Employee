package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2021/12/16
 * @desc 二清扩展成分BO
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingExtraComponentBo {

    /**
     * 扣款渠道
     */
    private String deductChannel;

    /**
     * 资方扣款金额
     */
    private Integer bankAmount;

    /**
     * 数禾保费
     */
    private Integer shuheAmount;

    /**
     * 已经分账资方金额
     */
    private Integer repaidBankAmount;

    /**
     * 还呗状态
     */
    private String hbPreStatus;

    /**
     * 实还金额
     */
    private Integer actualAmount;

    /**
     * 已经分账数禾金额
     */
    private Integer repaidShuHeAmount;

    /**
     * 预 实打标
     */
    private String preActualLabel;

    /**
     * 引起repayPlan变更的bizSerial,与transLog的bizSerial一致
     * 【目前只有富民灵活还款使用】，用于避免实结金额重复累加
     */
    private String updateBizSerial;

    /**
     * 资方服务费
     * 目前只有众安助贷ZHONGANBX使用,用户请结算统计服务费
     */
    private Integer fundServiceFee;


    private String bizSerial;

    /**
     * 清算交易编号,payment与渠道扣款流水号
     */
    private String settlementSerial;

    /**
     * 轻资产订单AMC模式，应还AMC资产管理费
     */
    private Integer dueAmcServiceFee;

    /**
     * 轻资产订单AMC模式，已还AMC资产管理费
     */
    private Integer repaidAmcServiceFee;

    /**
     * 轻资产订单AMC模式，未还AMC资产管理费
     */
    private Integer unpaidAmcServiceFee;
}
