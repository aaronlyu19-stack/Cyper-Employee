package cn.caijiajia.customercenter.customer.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 校验地址中是否包含乡镇村庄两个字以上实体类
 *
 * @author 陈敬轩
 * @date 2024/9/24 下午7:45
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAddressInfoBo {


    /**
     * 用户身份证地址中，同时包含"镇"，"乡"，"村"，“庄”中两个字及以上返回true，否则返回false
     */
    private boolean idAddIsVillage = false;

    /**
     * 用户LBS地址中，同时包含"镇"，"乡"，"村"，“庄”中两个字及以上返回true，否则返回false
     */
    private boolean lbsIsVillage = false;

}
