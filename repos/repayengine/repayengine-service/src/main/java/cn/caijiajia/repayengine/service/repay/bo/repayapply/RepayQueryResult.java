package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import com.google.common.base.Enums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2018/12/5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayQueryResult {

    /**
     * 错误码
     */
    private String specialStatus;

    private RepayResult result;

    @Deprecated//2022年04月14日14:15:25，由repaySuccessAmount代替，逐步迁移，故新增字段，避免影响全局
    private Integer successAmount;
    //扣款成功金额，2022年04月14日14:15:25新增
    private Integer repaySuccessAmount;

    private DeductBillExtInfo deductBillExtInfo;

    public DeductBillExtInfo fetchExtInfo() {
        if (deductBillExtInfo == null) {
            deductBillExtInfo = DeductBillExtInfo.deepClone(null);
        }
        return deductBillExtInfo;
    }

    public enum RepayResult {
        /**
         * 扣款状态
         */
        SUCCESS,
        PART_SUCCESS,
        FAILED,
        UNKNOWN;


        public static RepayResult value(String value) {
            return Enums.getIfPresent(RepayResult.class, value).orNull();
        }
    }
}
