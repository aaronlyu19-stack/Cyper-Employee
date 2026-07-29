package cn.caijiajia.hbloandeal.msg;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;


/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.msg
 * @date:2020/10/15
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HbloandealCollectionDataMsg {

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    private String traceId;

    private String event;
    private String behaviorId;
    private String correlationId;

}
