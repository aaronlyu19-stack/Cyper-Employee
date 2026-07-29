package cn.sunline.feignclient.utils;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.sunline.feignclient.constants.AssetTagEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.constants.TermStatusEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * @author yuyizhao
 */
public class EnumConverter {

    /**
     * loancore借据状态转loan订单状态
     * 支付成功之后开始才有借据
     * WRITE_OFF、SOLD无法直接映射,要通过标签转换
     * <p>
     * "T|已终止"暂无法映射
     *
     * @param status
     * @return
     */
    public static String loanCoreLoanStatus2orderStatus(String status, String businessType, String orderRespDesc, String processTagType) {
        return Optional.ofNullable(status).map(s -> {
            LoanStatusEnum loanStatusEnum = LoanStatusEnum.valueOf(s);
            switch (loanStatusEnum) {
                // 借款中(正常)
                case N:
                    if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(processTagType)) {
                        return StageOrderStatus.WRITE_OFF.name();
                    }
                    return StageOrderStatus.LENDING.name();
                // 已结清
                case S:
                case A:
                    return StageOrderStatus.PAY_OFF.name();
                // 已逾期
                case T:
                case O:
                    if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(processTagType)) {
                        return StageOrderStatus.WRITE_OFF.name();
                    }
                    return StageOrderStatus.EXCEED.name();
                // 退汇
                case R:
                    return StageOrderStatus.LEND_FAIL.name();
                // 出让
                case E:
                    return StageOrderStatus.SOLD.name();
                // 支付中
                case P:
                    if (BusinessTypeEnum.BALANCE_TRANSFER.toString().equals(businessType)
                            || BusinessTypeEnum.CASH.toString().equals(businessType)) {
                        return StageOrderStatus.THIRD_PAYING.name();
                    } else {
                        return StageOrderStatus.CREATED.name();
                    }
                    // 借款失败
                case F:
                    return Optional.ofNullable(orderRespDesc).filter(StringUtils::isNotBlank).orElse(StageOrderStatus.LEND_FAIL.name());
                default:
                    return null;
            }
        }).orElse(null);
    }


    /**
     * 支付成功才有期供
     * 支付成功前: CREATED|THIRD_PAYING|FAILED没有映射了
     * WRITING_OFF 废弃
     * WRITE_OFF|SOLD需要通过标签转换,无法直接转换
     * 退汇映射为失败
     *
     * @param status
     * @return
     */
    public static String termStatus2StagePlanStatus(String status, String handleTagType, String processTagType) {
        return Optional.ofNullable(status).map(s -> {
            TermStatusEnum termStatusEnum = TermStatusEnum.valueOf(s);
            switch (termStatusEnum) {
                // 待还款(借款中) 逾期
                case U:
                case X:
                case O:
                    // 核销和出让状态根据标签映射
                    if (AssetTagEnum.SOLD_LOAN_CORE.getTagType().equals(handleTagType)) {
                        return StageOrderStatus.SOLD.name();
                    }
                    if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(processTagType)) {
                        return StageOrderStatus.WRITE_OFF.name();
                    }
                    return StagePlanStatus.LENDING.name();
                // 已还清
                case S:
                case A:
                    return StagePlanStatus.PAY_OFF.name();
                case R:
                    return StagePlanStatus.FAILED.name();
                default:
                    return null;
            }
        }).orElse(null);
    }

}
