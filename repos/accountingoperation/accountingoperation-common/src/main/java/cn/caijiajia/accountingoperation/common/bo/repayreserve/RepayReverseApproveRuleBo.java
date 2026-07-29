package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
public class RepayReverseApproveRuleBo {
  @JSONField(serialize = false)
  private String departmentCode;
  @JSONField(serialize = false)
  private String departmentName;
  private List<RepayReverseApproveRuleItemBo> approveRuleItemBos;

  public RepayReverseApproveRuleItemBo findApproveRule(int todayAdjustAmt) {
    int amount = BigDecimal.valueOf(todayAdjustAmt).divide(new BigDecimal(100), RoundingMode.UP).intValue();
    List<RepayReverseApproveRuleItemBo> result = approveRuleItemBos.stream()
        .filter(it -> it.getMinAdjustAmt() <= amount && amount <= it.getMaxAdjustAmt()).collect(Collectors.toList());
    if(CollectionUtils.size(result) != 1){
      throw new CjjClientException(12001, "调账审批配置不存在");
    }
    return result.get(0);
  }

  private int yuan2Fen(int yuan){
    return yuan * 100;
  }

}
