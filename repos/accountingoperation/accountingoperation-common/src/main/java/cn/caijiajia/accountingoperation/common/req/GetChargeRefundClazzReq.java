package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午4:35
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeRefundClazzReq {

    @NotEmpty(message="网银流水不能为空")
    private List<String> bankSerials;

}
