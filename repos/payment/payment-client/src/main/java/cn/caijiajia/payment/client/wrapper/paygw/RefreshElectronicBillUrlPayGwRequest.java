package cn.caijiajia.payment.client.wrapper.paygw;

import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * RefreshElectronicBillUrlPayGwRequest
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RefreshElectronicBillUrlPayGwRequest extends BasePayGwRequest {

    /**
     * 待刷新回单文件名列表
     */
    private List<String> bucketFileNames;

    /**
     * 开始时间
     */
    private Date startDate;

    /**
     * 结束时间
     */
    private Date endDate;

}
