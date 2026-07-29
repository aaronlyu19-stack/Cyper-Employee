package cn.sunline.cls.base.facility.message.consumer;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author wangtaotao
 * @date 2022/3/3 17:35
 */
@Data
public class BpmLimitWhiteListMsg {
    private String startUid;
    private String startName;
    private String orderNo;
    private String issue;
    private String status;
    private String operator;
    /**
     * key
     * CJLX 场景类型
     * CZLX 操作类型
     * CEYY 超额原因
     * */
    private Map<String,String> dataMap;
    /**
     * key
     * BO_EU_OS_EDBMD_ZHXX
     * 子map key
     * YHUID 用户uid
     * ZHJE 账户节点
     * DYZHED 对应账户额度（元）
     */
    private List<Map<String,List<Map<String,String>>>> zdata;


}
