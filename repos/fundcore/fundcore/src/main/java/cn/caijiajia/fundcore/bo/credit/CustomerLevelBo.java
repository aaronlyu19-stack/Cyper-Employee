package cn.caijiajia.fundcore.bo.credit;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2021/09/16 上午10:11
 */
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "build")
@Data
public class CustomerLevelBo {
    /**
     * 用户 UID
     */
    private String uid;

    /**
     * 资方bank
     */
    private String bank;
}
