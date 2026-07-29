package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.utils.EnumConverter;
import com.google.common.collect.Lists;

import java.util.List;

public class OrderStatusConverter {
    public static final List<String> LEND_EXCEED = Lists.newArrayList(StageOrderStatus.EXCEED.name(),StageOrderStatus.LENDING.name());


    /**
     * loancore借据状态转loan订单状态
     * 支付成功之后开始才有借据
     * WRITE_OFF、SOLD无法直接映射,要通过标签转换
     * <p>
     * "T|已终止"暂无法映射
     *
     * @param
     * @return
     */
    public static String loanCore2LoanOrderStatus(LoanInfoNewItemFeign loanInfoNewItemFeign) {
       return EnumConverter.loanCoreLoanStatus2orderStatus(loanInfoNewItemFeign.getLoanStatus(), loanInfoNewItemFeign.getBusinessType(),
                loanInfoNewItemFeign.getOrderRespDesc(), loanInfoNewItemFeign.getProcessTagType());
    }

    public static String loanCore2LoanOrderStatusV2(LoanInfoNewItemFeignV2 loanInfoNewItemFeign) {
       return EnumConverter.loanCoreLoanStatus2orderStatus(loanInfoNewItemFeign.getLoanStatus(), loanInfoNewItemFeign.getBusinessType(),
                loanInfoNewItemFeign.getOrderRespDesc(), loanInfoNewItemFeign.getProcessTagType());
    }

    /**
     * 支付成功才有期供
     * 支付成功前: CREATED|THIRD_PAYING|FAILED没有映射了
     * WRITING_OFF 废弃
     * WRITE_OFF|SOLD需要通过标签转换,无法直接转换
     * 退汇映射为失败
     *
     * @param
     * @return
     */
    public static String termStatus2StagePlanStatus(LoanTermNewItemFeign loanTermNewItemFeign) {
        return EnumConverter.termStatus2StagePlanStatus(loanTermNewItemFeign.getTermStatus().name(), loanTermNewItemFeign.getHandleTagType(),
                loanTermNewItemFeign.getProcessTagType());
    }


    /**
     * 分期状态转换
     * @param loanTermNewItemFeign
     * @return
     */
    public static String termStatus2StagePlanStatusV2(LoanTermNewItemFeignV2 loanTermNewItemFeign) {
        return EnumConverter.termStatus2StagePlanStatus(loanTermNewItemFeign.getTermStatus().name(), loanTermNewItemFeign.getHandleTagType(),
                loanTermNewItemFeign.getProcessTagType());
    }
}
