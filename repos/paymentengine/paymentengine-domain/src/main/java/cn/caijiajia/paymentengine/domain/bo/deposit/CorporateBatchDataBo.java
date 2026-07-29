package cn.caijiajia.paymentengine.domain.bo.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/29 17:52
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateBatchDataBo {

    private Integer id;

    private String bizSerial;

    private String product;

    private String partner;

    private String bizCode;

    private Long amount;
}
