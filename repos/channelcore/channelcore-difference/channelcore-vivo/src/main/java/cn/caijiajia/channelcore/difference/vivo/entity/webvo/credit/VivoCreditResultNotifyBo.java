package cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit;

import cn.caijiajia.channelcore.service.bo.credit.CreditResultNotifyBo;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author xun.wang
 * @description VivoCreditResultNotifyBo
 * @date 2020/9/24 1:56 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCreditResultNotifyBo extends CreditResultNotifyBo {
	private static final long serialVersionUID = 5983678157093798343L;
    //用户ID
    private String openId;

    //合作方注册用户ID
    private String partnerOpenId;

    //vivo提交申请时的流水号
    private String creditRefNo;

    //合作方申请流水号
    private String partnerCreditRefNo;

    //产品信息
    private ProductInfo productInfo;

    //用户信息
    private LoanUserInfo loanUserInfo;

    //日期时间
    private String partnerBusinessTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfo{
        private Map<String,String> repaymentTypeMap;
        private List<Integer> installTotalCnt;
        private Map<String,String> dayInterestRateMap;
        private Map<String,String> monthInterestRateMap;
        private Map<String,String> yearInterestRateMap;
        private Map<String,String > periodFeeMap;
        private List<String> feeMessage;
        private Map<String, String>  loanPurposeMap;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanUserInfo{
        //日综合费率
        private String dayInterest;

        //月综合费率
        private String monthInterest;

        //年综合费率
        private String yearInterest;

        //日其他费率
        private String dayInsuranceRate;

        //月其他费率
        private String monthInsuranceRate;

        //年其他费率
        private String yearInsuranceRate;

        //额度类型
        //1：循环额度
        //2：非循环额度
        private String limitType;

        //账户状态
        //1：逾期
        //2：正常
        //3：已注销
        //4：是否可以重新授信申请(账户过期且结清或者账户销户都可以重新授信申请)
        //5：账户临时冻结
        //6：账户永久冻结
        //7：用户在其他渠道已逾期
        private Integer accountStatus;

        //还款日类型
        private Integer repaymentDateType;

        //List<还款日>
        private List<Date> repaymentDateList;

        // 账单日
        private Date billDay;

        // 用户额度信息
        private LimitInfo limitInfo;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LimitInfo{
        // 额度状态
        // 1：正常
        //2：失效
        //3：冻结
        private String limitStatus;

        // 总额度（有效的整数
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer totalLimit;

        // 剩余额度（有效的整数）
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainLimit;

        // 1：循环额度
        //2：非循环额度
        private String limitType;

        // 额度到期时间
        private String expireDate;

        //更新时间
        private String updateDate;

    }


}
