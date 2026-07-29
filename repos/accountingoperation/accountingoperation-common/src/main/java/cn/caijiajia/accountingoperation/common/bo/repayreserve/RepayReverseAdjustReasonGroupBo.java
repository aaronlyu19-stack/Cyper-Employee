package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseAdjustReasonGroupBo {
  private String adjustGroupCode;
  private String adjustGroupName;
  private String adjustDirection;
  private Date updatedAt;
  private String updatedBy;
  private String status;
  private List<RepayReverseAdjustReasonBo> reasonBoList;

  public boolean containsReason(String reason) {
    return CollectionUtils.isEmpty(reasonBoList) ? false : reasonBoList.stream().anyMatch(it -> it.getAdjustReasonCode().equals(reason));
  }


  public void filterReason(List<String> reasonCodes) {
    if (reasonBoList != null && reasonCodes != null) {
      reasonBoList = reasonBoList.stream()
          .filter(it -> reasonCodes.contains(it.getAdjustReasonCode())).collect(Collectors.toList());
    }
  }
}
