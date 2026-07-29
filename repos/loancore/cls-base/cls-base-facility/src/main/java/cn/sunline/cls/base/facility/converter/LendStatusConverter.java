package cn.sunline.cls.base.facility.converter;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.sunline.cls.param.enums.AssetTagEnum;
import cn.sunline.cls.param.enums.LoanStatusEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 核心订单状态转换器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/7/27
 */
public class LendStatusConverter {


    /**
     * loan订单状态转loancore借据状态
     * 支付成功之后开始才有借据
     * WRITE_OFF、SOLD无法直接映射,要通过标签转换
     *
     * @param status
     * @return
     */
    public static List<String> orderStatus2LoanCoreLoanStatus(String status) {
        List<String> loanStatus = Lists.newArrayList();
        return Optional.ofNullable(status).map(s -> {
            StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(s);
            switch (stageOrderStatus) {
                // 借款中(正常)
                case LENDING:
                    return Lists.newArrayList(LoanStatusEnum.N.getLoanStatus());
                // 已结清
                case PAY_OFF:
                    return Lists.newArrayList(LoanStatusEnum.S.getLoanStatus(), LoanStatusEnum.A.getLoanStatus());
                // 已逾期
                case EXCEED:
                    return Lists.newArrayList(LoanStatusEnum.O.getLoanStatus(), LoanStatusEnum.T.getLoanStatus());
                // 借款处理中
                case CREATED:
                case THIRD_PAYING:
                    return Lists.newArrayList(LoanStatusEnum.P.getLoanStatus());
                // 借款失败
                case LEND_FAIL:
                case LOAN_DENIED:
                case CANCELLED:
                    return Lists.newArrayList(LoanStatusEnum.F.getLoanStatus());
                //出让
                case SOLD:
                    return Lists.newArrayList(LoanStatusEnum.E.getLoanStatus());
                default:
                    return loanStatus;
            }
        }).orElse(loanStatus);
    }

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
}
