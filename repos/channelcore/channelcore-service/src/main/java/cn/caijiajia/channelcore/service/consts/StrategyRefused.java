package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * defult.auditcore.audit.outs.addcode[0]=存量客户|DAPI1006,DAPI1008,DAPI1009,DAPI1010,DAPI1011,DAPI1018
 * defult.auditcore.audit.outs.addcode[1]=地域不符|DAPI1003,DAPI1004,DAPI1005
 * defult.auditcore.audit.outs.addcode[2]=年龄不符|DAPI1017
 * defult.auditcore.audit.outs.addcode[3]=时间不符|DAPI1020,DAPI1021
 * defult.auditcore.audit.outs.addcode[4]=推送熔断|DAPI1027,DAPI1028,DAPI1030
 * defult.auditcore.audit.outs.addcode[5]=资质不符|DAPI1007,DAPI1001,DAPI1002,DAPI1012,DAPI1016,DAPI1013,DAPI1014,DAPI1022,DAPI1023,DAPI1024,DAPI1025,DAPI1026,DAPI1029
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/31
 */
@Getter
@AllArgsConstructor
public enum StrategyRefused {

    /**
     * 存量客户
     */
    STOCK_CUSTOMERS("存量客户"),
    /**
     * 地域不符
     */
    REGIONAL_DISCREPANCY("地域不符"),
    /**
     * 年龄不符
     */
    AGE_DISCREPANCY("年龄不符"),
    /**
     * 时间不符
     */
    TIME_DISCREPANCY("时间不符"),
    /**
     * 推送熔断
     */
    PUSH_FUSING("推送熔断"),
    /**
     * 资质不符
     */
    DISQUALIFICATION("资质不符"),
    /**
     * 重复提交
     */
    REPEATED_SUBMISSION("重复撞库"),

    ;

    private final String refusedMsg;

    public static StrategyRefused valueFrom(String refusedMsg) {
        return Arrays.stream(StrategyRefused.values())
                .filter(strategyRefused -> strategyRefused.getRefusedMsg().equals(refusedMsg))
                .findFirst()
                .orElse(DISQUALIFICATION);
    }
}
