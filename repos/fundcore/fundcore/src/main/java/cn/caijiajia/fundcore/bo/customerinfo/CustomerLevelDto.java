package cn.caijiajia.fundcore.bo.customerinfo;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2021/09/28 下午3:25
 */
@RequiredArgsConstructor(staticName = "build")
@Data
@Accessors(chain = true)
public class CustomerLevelDto {

    /**
     * 用户 UID
     */
    private String uid;

    /**
     * 资方
     */
    private String bank;

    /**
     * 客户等级
     */
    private String customerLevel;

    /**
     * 客户等级描述
     */
    private String customerLevelDesc;

    /**
     * customer_extend_info 主键 id
     */
    private Long customerExtendInfoId;
}
