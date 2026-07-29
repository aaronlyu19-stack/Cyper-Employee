package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * Created by roderickWang on 5/31/17.
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeRateInfo {
      private float lateFeeRate;
      private float annualFeeRate;
      private float interestRate;
      private float discountRate;
      private Integer stage;
      private Integer productId;
      private float feeRate;
      private String feeType;
      private float dayInterestRate;
      private float earlySettleFeeRate;
      private float drawCashFeeRate;
}
