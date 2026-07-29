package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 授信实时账户查询
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:12
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditRealAccountResult implements IBaseResult {

    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 授信状态
     */
    private String realAccountStatus;

    /**
     * 授信总额度
     */
    private Long creditLimit;

    /**
     * 可用额度
     */
    private Long availableLimit;

    /**
     * 开户日期
     */
    private String createdate;

    /**
     * 额度生效期
     */
    private String limitEffectiveDate;

    /**
     * 额度失效期
     */
    private String limitExpireDate;

    /**
     * 费率信息
     */
    private List<ProductRatesInfo> productInfo;

    /**
     * 在贷余额
     */
    private Long balance;

    /**
     * 可授信日期
     */
    private String enableCreditDate;

    /**
     * 可用信日期
     */
    private String enableLoanDate;
}
