package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.loanutil.bo.CardBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendParams {
    private String uid;
    private Integer principle;
    private Integer stage;
    private Account account;
    private String couponId;
    private CardBo debitCard;
    private CardBo creditCard;
    private String bank;
    private Boolean isFirstLend;
    private String cjjId;
    private Coupon coupon;
    private Integer totalLimit;
    private String assetId;

    private Integer productId;
    private Integer groupId;

    /** 中银无缝-借款意图 */
    private String comUseType;

    /** 借款账户类型，参见（LendAccountTypeEnum）*/
    private String lendAccountType;

    /** 保险借款请求参数 */
    private InsureLendReq insureLendReq;

    /** 借款类型 */
    private String lendType;

    /** 业务类型 **/
    private String businessType;

    /** 借款生命周期token */
    private String loanLifeToken;

    private String accountType;

    private Integer availableLimit;

    private Map<String,Object> extField;

    private String bizSerial;

    @ApiModelProperty("用户职业")
    private HashMap<String,String> userProfessionMap;

    @ApiModelProperty("公司名")
    private String company;

    @ApiModelProperty("收入")
    private HashMap<String,String> income;

    @ApiModelProperty("婚姻状态")
    private HashMap<String,String> marriageStatus;

    @ApiModelProperty("还款方式")
    private String repayWayType;

    @ApiModelProperty("预借款新老流程: 0老流程，1新流程")
    private Integer processFlag;

    @ApiModelProperty("借款用途")
    private String lendUse;

    @ApiModelProperty("资金断直连模式")
    private String fundLendMode;
}


