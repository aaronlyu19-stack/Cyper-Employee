package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * Date:2018/11/28
 * Time:下午1:28
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeOffLogsReq {
    /*
     * 银行流水号
     * */
    @NotEmpty
    private String bankSerial;
}
