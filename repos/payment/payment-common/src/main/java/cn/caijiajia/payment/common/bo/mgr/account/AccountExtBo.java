package cn.caijiajia.payment.common.bo.mgr.account;

import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 账户扩展类
 *
 * @author: wuqingwu
 * @create: 2025/09/03 11:50
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountExtBo {

    @ApiModelProperty("BPM流程ID")
    private String processInstId;


    /**
     * 深拷贝
     *
     * @param accountExtBo 账户扩展类
     * @return 账户扩展类
     */
    public static AccountExtBo deepClone(AccountExtBo accountExtBo) {
        if (accountExtBo == null) {
            return AccountExtBo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(accountExtBo), AccountExtBo.class);
    }
}
