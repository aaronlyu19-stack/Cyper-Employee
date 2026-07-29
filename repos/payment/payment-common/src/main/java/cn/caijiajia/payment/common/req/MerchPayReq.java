package cn.caijiajia.payment.common.req;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author LiLinZhi
 * @date 2018-11-11 下午5:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class MerchPayReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 普通大小金额「单位分」两种金额必传其一
     */
    private Integer amount;

    /**
     * 较大规模金额「单位分」两种金额必传其一
     */
    private Long largeAmount;

    @NotNull(message = "cardType 不能为空")
    private String cardType;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "name 不能为空")
    private String name;

    private String bizSerial;

    private String idCardNo;

    private Integer stage;

    private String creditNo;

    private Date merchDate;

    private String remark;

    private String product;

    /**
     * 对公对私
     */
    private AccountTypeEnum accountType;

    /**
     * 收款账户银行名称，如招商银行、工商银行等，对公代付必填
     */
    private String payeeBankName;

    /**
     * 收款账户银行全称，如招商银行天山支行 等，对公代付必填
     */
    private String payeeBankFullname;

    /**
     * 收款联行行号 对公代付必填
     */
    private String payeeBankAssociatedCode;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * 付方账号
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：DBTACC-付方帐号），对私（4.2.直接代发代扣：DBTACC-转出账号）
     */
    private String payAccnbr;

    /**
     * 付方开户地区代码
     * 目前对接招行使用：
     * 对公（3.6.直接支付：DBTBBK-付方开户地区代码），对私（4.2.直接代发代扣：BBKNBR-分行代码）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A01
     */
    private String dbtbbk;

    /**
     * 收方行地址
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：CRTADR-收方行地址），对私（4.2.直接代发代扣：EACCTY-他行户口开户地）
     */
    private String payeeBankAddress;

    /**
     * 收方省份
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    private String crtpvc;

    /**
     * 收方城市
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    private String crtcty;

    /**
     * 扩展域
     * key：payMainBody（付款主体），payPreparer（付款制单人），oracleOrderNo（每刻单据编号）
     */
    private JSONObject extend;

    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    @Setter
    @Getter
    private String loanLifeToken;

    /**
     * 助贷方主体
     */
    private String collaborativeEntity;

}

