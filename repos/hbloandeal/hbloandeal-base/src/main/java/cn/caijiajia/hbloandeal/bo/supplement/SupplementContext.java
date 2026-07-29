package cn.caijiajia.hbloandeal.bo.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.SupplementItemInfo;
import cn.caijiajia.hbloandeal.bo.SupplementListPageConfig;
import cn.caijiajia.hbloandeal.lend.v2.common.ContactInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 贷中补件相关上下文信息
 *
 * @author gyk
 * @date 2023/04/23 07:11 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementContext {

    // 贷中补件列表项跟中台风险阻断类型映射
    private Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemTypeMap;

    // 每个补件项灰度配置,补件次数设置
    private Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig;

    // 补件跳转对客信息配置(包含单一补件信息 和 补件列表信息)
    private SupplementJumpInfoConfig supplementJumpInfoConfig;

    // 单个补件项退出拦截框信息
    private Map<LoanSupplementItem, ExitInterceptInfo> exitInterceptInfoMap;

    // 列表页信息
    private SupplementListPageConfig supplementListPageConfig;

    // 补件列表页-通讯录信息
    private ContactInfo contactInfo;

    // 补件列表页-通讯录剩余上限制次数
    private Integer contactLimitUp;

    // 补件列表页-每个补件项的配置信息
    private Map<LoanSupplementItem, SupplementItemInfo> listSupplementItemMap = Maps.newHashMap();


    // 获取单一补件项的配置信息
    public SupplementInLoaningConfig querySupplementInLoaningConfig(BlockSupplementInfoType blockSupplementInfoType,
                                                                  Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemMap,
                                                                  Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig) {
        LoanSupplementItem loanSupplementItem = queryLoanSupplementItem(blockSupplementInfoType, loanSupplementItemMap);
        if (loanSupplementItem == null) {
            return null;
        }
        return supplementInLoaningConfig.get(loanSupplementItem);
    }

    // 获取和中台映射后的补件类型
    public LoanSupplementItem queryLoanSupplementItem(BlockSupplementInfoType blockSupplementInfoType, Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemMap) {
        return loanSupplementItemMap.entrySet().stream()
                .filter(entry -> entry.getValue().contains(blockSupplementInfoType))
                .findFirst().map(Map.Entry::getKey).orElse(null);
    }

}
