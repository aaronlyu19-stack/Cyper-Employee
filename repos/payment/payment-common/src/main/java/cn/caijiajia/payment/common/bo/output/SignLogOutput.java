package cn.caijiajia.payment.common.bo.output;

import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2019-05-08 10:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SignLogOutput extends BasePagingResultResp {
    private List<SignLogBo> records;
}
