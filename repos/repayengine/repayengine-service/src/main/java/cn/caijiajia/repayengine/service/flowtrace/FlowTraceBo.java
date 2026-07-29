package cn.caijiajia.repayengine.service.flowtrace;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import lombok.*;

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/17 14:02
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowTraceBo {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 同repay_apply表的bizSerial
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String repayLifeToken;

    /**
     * 扩展信息
     */
    private Map<String,String> bizDataMap;

}
