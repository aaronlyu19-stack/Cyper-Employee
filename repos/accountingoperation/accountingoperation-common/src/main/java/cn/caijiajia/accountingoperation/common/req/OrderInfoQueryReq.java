package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/12 20:41
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderInfoQueryReq {
    private String accountNo;

    private String customerNo;

    private String mobile;

    private String orderNo;

    private String orderStatus;

    private String name;

    private String identificationNo;

    private String businessType;

    private String orderBegin;

    private String orderEnd;

    private String uid;

    private String channel;

    private String effect;

    private String status;

    private String companyBody;

    private String bank;

    private Integer pageSize;

    private Integer currentPage;

    private Long totalCount = 0L;

    public  boolean validateBaseInput(){
        if(StringUtils.isBlank(this.accountNo) && StringUtils.isBlank(this.customerNo) && StringUtils.isBlank(this.mobile)
                && StringUtils.isBlank(this.orderNo) && StringUtils.isBlank(this.name) && StringUtils.isBlank(this.identificationNo)){
            return false;
        }
        return true;
    }

}
