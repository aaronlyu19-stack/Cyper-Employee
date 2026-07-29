package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author limingliang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserLimitAccount {

    /**
     * 账户号
     */
    private String accountNo;

    /**
     * 业务类型，一个业务类型对应一个账户，一一对应
     */
    private String businessType;

    /**
     * 真实的额度账户类型
     */
    private String actualAccountType;

    private Integer limit;

    private Integer availableLimit;

    private Date createdAt;

    /**
     * 账户是否冻结
     */
    private Boolean frozen;

    /**
     * 对客授信额度
     */
    private Integer customerLimit;

    /**
     * 对客可用额度
     */
    private Integer customerAvailableLimit;
}
