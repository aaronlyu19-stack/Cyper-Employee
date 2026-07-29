package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Date 2019/2/14
 * @Time 上午11:46
 * @Author LiLongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChargeUpLogsResp {
    private List<ChargeUpInfoBo> chargeUpInfoBos;

    private int totalPage;

    private int totalCount;

    private int pageIndex;
}
