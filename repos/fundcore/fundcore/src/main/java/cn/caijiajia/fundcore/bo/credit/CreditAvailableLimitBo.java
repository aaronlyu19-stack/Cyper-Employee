package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.enums.CreditOperateType;
import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditAvailableLimitBo {

    private String uid;

    private String bank;

    private String assetId;

    private BigDecimal amount;

    private CreditOperateType creditOperateType;


}
