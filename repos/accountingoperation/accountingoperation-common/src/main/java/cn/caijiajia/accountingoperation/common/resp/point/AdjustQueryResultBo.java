package cn.caijiajia.accountingoperation.common.resp.point;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:分页查询结果
 * User: SiYao
 * Date: 2020-10-23
 * Time: 3:05 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AdjustQueryResultBo {

    /**
     * 总记录数
     */
    private long total;
    /**
     * 当前页结果
     */
    private List<AdjustQueryResp> rows;

}
