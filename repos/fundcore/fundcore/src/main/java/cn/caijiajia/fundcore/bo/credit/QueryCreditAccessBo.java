package cn.caijiajia.fundcore.bo.credit;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 授信准入查询参数
 *
 * @author liuchenglong
 * @date 2021/09/15 下午2:49
 */
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "build")
@Data
public class QueryCreditAccessBo {

    /**
     * 用户 UID
     */
    private String uid;

    /**
     * 资方bank
     */
    private String bank;

    /**
     * 客户等级
     */
    private String customerLevel;
}
