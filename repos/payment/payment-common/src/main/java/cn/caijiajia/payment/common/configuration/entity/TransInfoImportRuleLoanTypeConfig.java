package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.WithdrawStepEnum;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 提现业务相关配置
 */
@Setter
@Getter
public class TransInfoImportRuleLoanTypeConfig {

    // 贷：贷；贷方；收入；流入；C
    // 借：借；借方；支出；流出；D
    private Map<LoanTypeEnum, List<String>> loanTypeMap = Maps.newHashMap();

}
