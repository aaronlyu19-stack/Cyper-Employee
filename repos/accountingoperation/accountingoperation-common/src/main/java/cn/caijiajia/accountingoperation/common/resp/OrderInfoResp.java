package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/12 20:50
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderInfoResp {
    private String name ;

    private String identificationNo;

    private String accountNo;

    private String mobile;

    private String uid;

    private String bank;
    //
    private String date;

    private String orderNo;

    private String businessType;

    private String creditCardNo;

    private String principle;

    private String orderStatus;

    private String orderStatusType;

    private String productType;
}
