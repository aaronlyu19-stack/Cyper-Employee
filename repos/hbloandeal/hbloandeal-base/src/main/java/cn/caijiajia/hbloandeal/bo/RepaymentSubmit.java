package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentSubmit {

    private List<String> repaymentList;

    private String repaymentType;

    private String debitCardId;

    private String seqNo;

    private String vcode;

    private Integer repaymentAmount;

    private Integer discountAmount;

    private String bank;

    private String assetId;
}
