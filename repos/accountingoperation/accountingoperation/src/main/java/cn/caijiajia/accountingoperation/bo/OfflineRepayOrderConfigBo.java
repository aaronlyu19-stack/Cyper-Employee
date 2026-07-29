package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2019/1/10
 * Time:下午7:52
 *
 * @author:lilongsheng
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayOrderConfigBo {
    private List<FilterCriteria> filterCriteriaList = Lists.newArrayList();

    private List<String> filterBankList = Lists.newArrayList(BankEnum.BOC.toString());

    private List<String> filterBizTypeList = Lists.newArrayList(BusinessTypeEnum.TRAFFIC_TRANSFER.toString(),BusinessTypeEnum.TT_CASH.toString());


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FilterCriteria {

        private String bank;

        private String businessType;
    }

}
