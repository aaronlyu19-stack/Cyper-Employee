package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 断直连放款申请参数
 *
 * @author chenyeting
 * @date 2022-11-21
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyLendReq {
    /**
     * 放款资方
     */
    private String fund;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 借款金额
     */
    private int amount;
    /**
     * 借款期数
     */
    private int stage;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 放款业务流水号
     */
    private String bizSerial;
    /**
     * 放款卡
     */
    private String lendCardNo;
    /**
     * 还款卡
     */
    private String repayCardNo;
    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 是否首届
     */
    private Boolean firstLend;

    /**
     * loanLifeToken
     */
    private String loanLifeToken;

    /**
     * 产品
     */
    private String product;
    /**
     * 对客年利率
     */
    private BigDecimal annualFeeRate;

    /**
     * 借款用途
     */
    private String loanUse;
    /**
     * 业务模式
     */
    private String businessMode;

    /**
     * 执行模式
     */
    private String executeMode;

     /**
     * 风险一审返回数据
     */
    private Map<String, Object> cutLineCreditParam;

    /**
     *lendsource
     */
    private String channel;

    /**
     * 用户信息
     */
    private Map<String, Object> userInfo;

    /**
     * 借款卡信息
     */
    private Map<String, Object> lendCardBo;

    /**
     * 还款卡信息
     */
    private Map<String, Object> repayCardBo;

    /**
     * 扩展字段 productCd
     */
    private JSONObject extField;


    @Getter
    @Setter
    @Builder
    public static class UserInfo {
        /**
         * 用户姓名
         */
        private String userName;
        /**
         * 身份证号码
         */
        private String idNo;
        /**
         * 身份证地址
         */
        private String idAddress;
        /**
         * 手机号
         */
        private String userMobile;
        /**
         * 性别
         */
        private String sex;
        /**
         * 身份证开始日期
         */
        private String cardValidDateBegin;
        /**
         * 身份证结束日期
         */
        private String cardValidDateEnd;
        /**
         * hb内部id
         */
        private String cjjId;
        /**
         * 紧急联系人手机号
         */
        private String closeMobile;
        /**
         * 紧急联系人姓名
         */
        private String closeName;
        /**
         * 一般联系人手机号
         */
        private String commonMobile;
        /**
         * 一般联系人姓名
         */
        private String commonName;
        /**
         * LBS居住地址
         */
        private String address;
        /**
         * 民族
         */
        private String nation;
        /**
         * 用户uid
         */
        private String uid;
        /**
         * 邮箱
         */
        private String email;
        /**
         * 客户额度
         */
        private Integer customerLimit;
        /**
         * 客户可用额度
         */
        private Integer availableLimit;

        /**
         * 账户号
         */
        private String accountNo;
    }

    @Getter
    @Setter
    @Builder
    public static class LendCardBo {
        /**
         * 放款卡相关信息 卡号
         */
        private String cardNo;
        /**
         * 卡名称
         */
        private String cardName;
        /**
         * 持卡人姓名
         */
        private String name;
        /**
         * 银行预留手机号
         */
        private String mobile;
        /**
         * 银行名称
         */
        private String bankName;
    }


    @Getter
    @Setter
    @Builder
    public static class RepayCardBo {
        /**
         * 还款卡相关信息 卡号
         */
        private String cardNo;
        /**
         * 卡名称
         */
        private String cardName;
        /**
         * 持卡人姓名
         */
        private String name;
        /**
         * 银行预留手机号
         */
        private String mobile;
        /**
         * 银行名称
         */
        private String bankName;
    }

    @Getter
    @Setter
    @Builder
    public static class ExtFieldBo {
        /**
         * 职业
         */
        private String job;
        /**
         * 交易场景
         */
        private String productCd;
        /**
         * 收款账号
         */
        private String cardNo;
        /**
         * 收款人名称
         */
        private String name;
        /**
         * 收款银行名称
         */
        private String payeeBankName;
        /**
         * 收款账户银行全称，如招商银行天山支行
         */
        private String payeeBankFullname;
        /**
         * 收款开户行省份
         */
        private String crtpvc;
        /**
         * 收款开户行城市
         */
        private String crtcty;
    }
}
