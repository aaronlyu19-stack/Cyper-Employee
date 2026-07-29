package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepaySubmitRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 6253948126009563510L;
    /**
     * 还款单号
     **/
    @NotBlank(message = "‘还款单号’必填")
    private String repaymentNo;

    /**
     * 用户 ID
     **/
    private String userId;

    /**
     * 提现单号
     **/
    @NotBlank(message = "‘提现单号’必填")
    private String paymentNo;

    /**
     * 还款期数
     *
     * “,”分割，示例:1,2,3
     * 任意金额还款:传递 0
     * 结清还款:传递 9999
     *
     **/
    @NotBlank(message = "‘还款期数’必填")
    private String period;

    /**
     * 还款金额
     **/
    private Integer repaymentAmount;

    /**
     * 交易时间
     **/
    private String tradeTime;

    /**
     * 交易类型
     * 支付:PAY
     **/
    @NotBlank(message = "‘交易类型’必填")
    private String tradeType;

    /**
     * 交易备注
     **/
    private String tradeMark;

    /**
     * 收款类型
     *
     * WITHHOLD 自动代扣 REPAYMENT 主动还款
     **/
    @NotBlank(message = "‘收款类型’必填")
    private String type;

    /**
     * 银行卡信息
     **/
    @NotNull
    @Valid
    private BankCardInfo bankCardInfo;

    /**
     * 回调地址
     **/
    private String notifyUrl;

    /**
     * 拓展信息
     **/
    private String extendedInfo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class BankCardInfo{

        /**
         * 银行编号
         **/
        private String bankNo;

        /**
         * 银行名称
         **/
        private String bankName;

        /**
         * 用户证件类型
         *
         * 0 身份证
         * 1 护照
         * 2 军官证
         * 3 士兵证
         * 4 台胞证
         * 5 临时身份证
         * 6 户口本
         * 7 其它类型证件
         * 8 回乡证
         * 9 警官证
         * 10 外交人员身份证
         * 11 外国人居留许可证
         * 12 边民出入境通行证
         *
         **/
        private String certificateType;

        /**
         * 用户证件编号
         **/
        private String certificateNo;

        /**
         * 手机号
         **/
        private String userTel;

        /**
         * 姓名
         **/
        private String username;

        /**
         * 卡号
         **/
        private String cardNo;

        /**
         * 代扣协议编号
         **/
        private String agreementNo;

    }

}
