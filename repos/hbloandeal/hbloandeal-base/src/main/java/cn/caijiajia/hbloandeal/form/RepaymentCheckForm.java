package cn.caijiajia.hbloandeal.form;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Created by zhangrong on 17/8/8.
 */
@Data
public class RepaymentCheckForm {

    private List<String> repaymentList;

    private String repaymentType;

    private Integer totalAmount;

    /**业产品类型*/
    private String productType;

    private List<String> billCycleList;


    public void validate() {
        if (StringUtils.isEmpty(this.repaymentType)) {
            throw new CjjClientException();
        }
        if(StringUtils.isEmpty(productType) && CollectionUtils.isEmpty(repaymentList)){
            throw new CjjClientException();
        }
    }

}
