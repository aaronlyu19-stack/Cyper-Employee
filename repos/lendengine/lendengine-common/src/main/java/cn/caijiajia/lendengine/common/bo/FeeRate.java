package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by roderickWang on 5/31/17.
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeRate {
      private float lateFeeRate;//滞纳金费率
      private float annualFeeRate;//年化利率
      private float interestRate;//罚息费率
      private float discountRate;//折扣费率
      private Integer stage;
      private Integer productId;
      private Integer groupId;
      private float feeRate;//手续费(按月费率)
      private String feeType;
      private float dayInterestRate;
      private float earlySettleFeeRate;
      private float drawCashFeeRate;
}
