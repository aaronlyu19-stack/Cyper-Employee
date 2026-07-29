package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class StagePlanStatusHelper {
    private final StagePlanStatus hbStatus;
    private final StagePlanStatus fundStatus;

    @Override
    public int hashCode() {
        return hbStatus.hashCode() * 31 + fundStatus.hashCode();
    }

    public Boolean stateConsistent(){
        return hbStatus.equals(fundStatus);
    }

    public Boolean hbSettle(){
        return hbStatus.equals(StagePlanStatus.PAY_OFF)||hbStatus.equals(StagePlanStatus.FAILED);
    }
    public Boolean fundSettle(){
        return fundStatus.equals(StagePlanStatus.PAY_OFF)||fundStatus.equals(StagePlanStatus.FAILED);
    }

    public Boolean fundUnPaid() {
        return fundStatus.equals(StagePlanStatus.LENDING);
    }

    public Boolean hbUnPaid() {
        return hbStatus.equals(StagePlanStatus.LENDING);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof StagePlanStatusHelper) {
            StagePlanStatusHelper other = (StagePlanStatusHelper) obj;
            return this.hbStatus.equals(other.hbStatus)&&this.fundStatus.equals(other.fundStatus);
        }
        return false;
    }

    public static StagePlanStatusHelper valueOf(StagePlan stagePlan){
        return new StagePlanStatusHelper(StagePlanStatus.valueOf(stagePlan.getHbStatus()), StagePlanStatus.valueOf(stagePlan.getFundStatus()));
    }
}
