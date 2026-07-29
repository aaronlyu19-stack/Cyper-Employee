package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @author xun.wang
 * @description QueryCreditResponseBo
 * @date 2020/7/17 3:42 下午
 */
@Setter
@Getter
public class QueryCreditResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 18501538437810179L;

	private String userId;//合作方用户ID

    private String applyNo;//申请请求流水号
    
    private String lawId;//内部申请案件号

    private Integer maxAmount;//acl账户可用额度
    
    private Integer limit;//授信额度

    private Integer minAmount;//最小申请金额

    private Integer rangeAmount;//   颗粒度

    private Integer loanUnit;//借款期限单位

    private List<Integer> loanTerm;//借款期限单位 1：日、2：月

    private List<Float> loanRate;//年费率(%)

    private List<Float> loanDayRate;//日费率(%)

    private Long approvalTime;//授信通过时间戳

    private Long userApplyPrimaryId;//用户进件记录主键

    private String accountStatus;

    private Date ExpiryTime;

    private List<FeeRateInfo> feeRateInfoList;

    /** 账户身份证 **/
    private String identificationNo;

    private String message;

    //授信申请时间
    private Long applyTime;

    //用户id
    private String uid;

    /**
     * 拒绝截止日期
     */
    private Long rejectEndTime;

    // 授信账户状态
    private String creditAccountStatus;

    // 最大年利率
    private Float maxLoanRate;

    // 最小年利率
    private Float minLoanRate;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FeeRateInfo {
        /** 期数 **/
        private Integer stage ;
        /** <strong>实际月费率</strong>
         *  * 月费率是通过 excel pmt公式计算得来
         *  * 月费率不适用于对客展示
         *  * 实际年化费率 = 实际月费率 * 12 * 1.8
         *  **/
        private float feeRate;
        /** <strong>实际日费率</strong>
         *  * 实际日费率 = 实际月费率 / 30
         *  **/
        private float dayFeeRate;
        /** <strong>名义年化费率</strong>
         *  * 对客展示年化费率
         *  * 除以12展示月费率
         *  **/
        private float annualFeeRate;
    }
}
