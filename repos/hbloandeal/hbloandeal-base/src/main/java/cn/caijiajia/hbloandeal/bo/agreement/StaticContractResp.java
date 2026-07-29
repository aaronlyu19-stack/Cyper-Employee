package cn.caijiajia.hbloandeal.bo.agreement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: chenyeting
 * @Date: Created in 下午4:44 2023/6/09
 * @Description: 协议返回对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaticContractResp{

    /** 协议id */
    private String id;
    /** 协议评审 */
    private String label;
    /** 协议模板code */
    private String templateCode;
    /** 跳转链接 */
    private String jumpUrl;
}
