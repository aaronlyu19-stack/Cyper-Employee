package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 通知授信信息变更
 **/
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NotifyCreditChangeDto {


    /**
     * uid
     */
    private String uid;

    /**
     * id
     */
    private Integer id;

    /**
     * 操作日志类型
     */
    private OperationLogBizTypeEnum operationLogBizTypeEnum;


    /**
     * 额度
     */
    private Integer limit;

    /**
     * 授信可用额度
     */
    private Integer availableLimit;

    /**
     * 到期日期
     */
    private Date expireDate;

    /**
     * fundcore授信状态
     */
    private String creditStatus;

    /**
     * fundcore 账户状态
     */
    private AccountStatusEnum accountStatus;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;


    /**
     * 业务请求号
     */
    private String bizSerial;

    /**
     * 之前的授信数据
     */
    private CreditInfo oldCreditInfo;

    /**
     * 对客利率
     */
    private BigDecimal fundInterestRate;

    /**
     * 共享组
     */
    private String shareGroup;

    /**
     * 授信有效期
     */
    private String creditEffectiveDate;

    /**
     * 临时总额度
     */
    private Integer temporaryTotalLimit;

    /**
     * 临时可用额度
     */
    private Integer temporaryAvailableLimit;

    /**
     * 临额到期日yyyy-MM-dd
     */
    private Date temporaryDueDate;


}
