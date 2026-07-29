package cn.caijiajia.repayengine.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRealInfo {

    String uid;
    /**
     * 真实姓名
     */
    String name;
    /**
     * 身份证号
     */
    String idNo;
}
