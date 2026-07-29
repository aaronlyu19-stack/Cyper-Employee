package cn.caijiajia.hbloandeal.bo.convenient;

import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.*;
import org.assertj.core.util.Lists;

import java.util.List;

/**
 * 极速借款三期校验配置
 *
 * @author gyk
 * @date 2023/11/14 15:06
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientV4CheckConfigBo {

    // 支持的账户类型
    private List<String> supportAccountList;

    // 支持的业务类型
    private List<String> supportBizTypeList = Lists.newArrayList(BusinessTypeEnum.CASH.name(), BusinessTypeEnum.BALANCE_TRANSFER.name(), BusinessTypeEnum.BUSINESS_LOAN.name());

    // 当前可用额度/用户授信额度
    private Double limitProportion;

    // 最低可用额度
    private Integer minAvailableLimit;

    // 重资产订单业务类型列表
    private List<String> heavyBizTypeList = Lists.newArrayList(BusinessTypeEnum.CASH.name(), BusinessTypeEnum.BALANCE_TRANSFER.name(), BusinessTypeEnum.BUSINESS_LOAN.name());


}
