package cn.caijiajia.hbloandeal.bo.lendv2;

import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import lombok.*;

/**
 * @author shehong
 * @date 2019/11/21
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendCacheInfo {

    public static final String ASSET_BANK = "assetBank";
    public static final String ASSET_PRODUCT_ID = "assetProductId";
    public static final String TRY_LEND_V2_INFO = "tryLendV2Info";
    public static final String LIGHT_ASSET_BANK_LEND = "lightAssetBankLend";
    public static final String LEND_AMOUNT = "lendAmount";
    public static final String STAGE = "stage";
    public static final String REPAYMENT_METHOD = "repaymentMethod";
    public static final String ACCOUNT_TYPE = "accountType";
    public static final String BIZ_TYPE = "bizType";
    public static final String TRY_LEND_V2_REQ = "tryLendV2Req";
    public static final String AGREE_PBC_AGREEMENT_BANK = "agreePbcAgreementBank";
    public static final String COUPON_ID = "couponId";



    //借款第一步请求参数；
    private TryLendV2Req tryLendV2Req;

    //资金方
    private String assetBank;

    //资金方产品
    private String assetProductId;

    //账户类型
    private String accountType;

    //同意人行弹框的资金方
    private String agreePbcAgreementBank;

    //业务类型
    private String bizType;

    //借款第一步返回客户端数据
    private TryLendV2Info tryLendV2Info;

    // 是否从轻资产入口借款；
    private boolean lightAssetBankLend;

    //借款金额；
    private Integer lendAmount;

    //借款期数；
    private Integer stage;

    //还款方式；
    private String repaymentMethod;

    //优惠券id
    private String couponId;

}
