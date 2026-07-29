package cn.caijiajia.paymentengine.domain.bo.contract;

import com.alibaba.fastjson.JSON;
import lombok.*;

import java.util.Collections;

/**
 * 绑卡协议扩展对象
 * @description:
 * @author: wuqingwu
 * @create: 2024/07/09 19:24
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractExtInfo {


    /**
     * r_c 渠道
     */
    private String channel;
    /**
     * p_i app版本号
     */
    private String iv;
    /**
     * p_o 操作系统
     */
    private String operationSystem;
    /**
     * p_m 应用市场
     */
    private String appMarket;
    /**
     * 失败描述
     */
    private String failMessage;


    /**
     * 创建对象
     * @param extInfo 扩展对象
     * @return 扩展对象
     */
    public static ContractExtInfo deepClone(ContractExtInfo extInfo) {
        if (extInfo == null) {
            return ContractExtInfo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), ContractExtInfo.class);
    }
}
