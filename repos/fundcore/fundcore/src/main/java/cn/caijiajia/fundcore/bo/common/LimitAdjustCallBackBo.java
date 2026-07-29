package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitAdjustCallBackBo implements IBaseResult{
    @Override
    public StatusEnum getStatus() {
        return null;
    }

    @Override
    public void setStatus(StatusEnum status) {

    }

    @Override
    public String getRetCode() {
        return null;
    }

    @Override
    public void setRetCode(String retCode) {

    }

    @Override
    public String getRetMsg() {
        return null;
    }

    @Override
    public void setRetMsg(String retMsg) {

    }

    /**
     * 处理结果代码
     */
    private String code;
    /**
     * 授信申请号
     */
    private String creditApplyNo;
    /**
     * 变更类型
     */
    private String businessType;
    /**
     *客户编号
     */
    private String memberId;
    /**
     *通知类型
     */
    private String notifyType;
    /**
     *调整时间
     */
    private String changeTime;
    /**
     *额度有效开始时间
     */
    private String validityStartDate;
    /**
     *额度有效开始时间
     */
    private String validityEndDate;
    /**
     *调整前额度
     */
    private String changeBeforeAmount;
    /**
     *调整后额度
     */
    private String changeAfterAmount;
    /**
     *调整前利率
     */
    private String changeBeforeRate;
    /**
     *调整后利率
     */
    private String changeAfterRate;
}
