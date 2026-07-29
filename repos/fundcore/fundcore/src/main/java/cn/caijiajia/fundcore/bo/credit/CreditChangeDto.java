package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 授信信息变更
 **/
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditChangeDto {

    /**
     * 变更授信属性类型
     */
    private OperationLogBizTypeEnum bizType;

    /**
     * uid
     */
    private String uid;

    /**
     * 授信变更的属性值
     */
    private Object value;

    /**
     * bank
     */
    private String bank;
}
