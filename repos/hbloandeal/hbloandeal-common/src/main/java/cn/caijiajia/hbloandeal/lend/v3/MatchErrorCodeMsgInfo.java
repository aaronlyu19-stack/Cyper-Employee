package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import lombok.*;

import java.util.Map;

/**
 * 确认框信息；
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchErrorCodeMsgInfo {

    /**
     * 提示类型
     */
    private String type;

    /**
     * 确认框
     */
    private ConfirmInfo confirmInfo;

    /**
     * 提示框
     */
    private AlertInfo alertInfo;

    /**
     * 备用字段
     */
    private Map<String,Object> spareField;

}
