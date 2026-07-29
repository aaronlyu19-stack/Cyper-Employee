package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCommonResult  implements IBaseResult {
    private StatusEnum status;
    private String retCode;
    private String retMsg;
    private String applyNo;
    private String uid;
    private Object result;
    private Integer creditLimit; // 提额后总额度
    private Integer creditAvailableLimit; // 提额后有效额度
    private Date creditEndDt;    // 提额有效期
    /**
     * 授信状态
     */
    private String userStu;
}
