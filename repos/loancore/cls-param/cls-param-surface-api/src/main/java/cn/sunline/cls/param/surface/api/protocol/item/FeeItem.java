package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.common.enums.Indicator;

/**
 * @author zzq
 * @date 2020/5/17
 *
 *  描述数禾费项定价页面 vo
 */
public class FeeItem {

    /**
     担保费
     */
    private Indicator guaranteeFee;

    /**
     逾期违约金
     */
    private Indicator lateFee;

    /**
     还款日变更手续费
     */
    private Indicator cycleDayChange;

    /**
     展期手续费
     */
    private Indicator extend;

    /**
     提前结清手续费
     */
    private Indicator advSettleInd;

    public FeeItem() {
    }

    public FeeItem(Indicator guaranteeFee, Indicator lateFee, Indicator cycleDayChange, Indicator extend, Indicator advSettleInd) {
        this.guaranteeFee = guaranteeFee;
        this.lateFee = lateFee;
        this.cycleDayChange = cycleDayChange;
        this.extend = extend;
        this.advSettleInd = advSettleInd;
    }

    public Indicator getGuaranteeFee() {
        return guaranteeFee;
    }

    public void setGuaranteeFee(Indicator guaranteeFee) {
        this.guaranteeFee = guaranteeFee;
    }

    public Indicator getLateFee() {
        return lateFee;
    }

    public void setLateFee(Indicator lateFee) {
        this.lateFee = lateFee;
    }

    public Indicator getCycleDayChange() {
        return cycleDayChange;
    }

    public void setCycleDayChange(Indicator cycleDayChange) {
        this.cycleDayChange = cycleDayChange;
    }

    public Indicator getExtend() {
        return extend;
    }

    public void setExtend(Indicator extend) {
        this.extend = extend;
    }

    public Indicator getAdvSettleInd() {
        return advSettleInd;
    }

    public void setAdvSettleInd(Indicator advSettleInd) {
        this.advSettleInd = advSettleInd;
    }

    @Override
    public String toString() {
        return "FeeItem{" +
                "guaranteeFee=" + guaranteeFee +
                ", lateFee=" + lateFee +
                ", cycleDayChange=" + cycleDayChange +
                ", extend=" + extend +
                ", advSettleInd=" + advSettleInd +
                '}';
    }
}
