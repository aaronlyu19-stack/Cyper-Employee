package cn.caijiajia.channelcore.entity.mqdto;

import java.util.Date;
import java.util.List;
import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.loan.common.bo.LockPlanLogBo;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.Data;

@Data
public class TradeMsgRabbitMqRequest extends RabbitRequestBody {
	private static final long serialVersionUID = 8024116879411097844L;
	
	private String uid;
    //如果成功金额是0，则是失败，successAmount=totalAmount则是全部成功
    private TransType transType;

    private String cardNo;
    private String cardBank;
    private Integer successAmount;
    private Integer totalAmount;

    private Date transDate;
    private List<RepayDetail> repayDetailList;
    private String transLogId;
    private String incomeSerial;
    private String bank;

    //仅有在放款交易的时候有值
    private String stageOrderNo;
    private String cusOrderId;
    private PayBusinessTypeEnum lendBusinessType;
    private String accountNo;
    private String product;

    //仅在还款交易的时候有值
    private DeductTypeEnum deductType;
    private String payType;

    //如果是true，需要（loanproduct和bankgateway）忽略这个消息
    private Boolean msgIgnored;

    private Integer lendCountByType;

    /**
     * 真实还款入账总金额
     */
    private int realTotalRepayAmount;

    @Data
    public static class RepayDetail {
        private String stageOrderNo;
        private Integer stage;
        private Integer totalStage;
        private PayBusinessTypeEnum orderBusinessType;
        private RepayStatusEnum repayStatus;
        private Integer amount;
        private String accountNo;
        private String product;
        private String bank;
        private LockPlanLogBo lockPlanLog;
        private String incomeSerial;

        private Date repaymentDate;

        private String uid;

        private String stagePlanNo;

        /**
         * 本次还款入账成分
         */
        private List<ComponentsEnum> repayComponents;
        /**
         * 分期本次应还金额
         */
        private int repayAmount;
        /**
         * 分期总应还金额
         */
        private int leftAmount;
        /**
         * 实际还款总金额
         */
        private int realRepayAmount;
        /**
         * 还款本金
         */
        private int principle;
        /**
         * 还款手续费
         */
        private int fee;
        /**
         * 还款担保费
         */
        private int warrantyFee;
        /**
         * 还款滞纳金
         */
        private int lateFee;
        /**
         * 还款罚息
         */
        private int interest;
        /**
         * 还款服务费
         */
        private int merchantFee;
    }

    public enum TransType {
        USER_PAY, MERCHANT_PAY, OFFLINE_REPAY, BATCH_USER_PAY, REFUND
    }

    public enum RepayStatusEnum {
        SUCCESS, FAILED, PARTIAL_SUCCESS, UNKNOWN
    }
}
