package cn.sunline.cls.base.facility.message.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wangtaotao
 * @date 2022/3/3 18:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LimitWhiteListMsgBo {

    private String startName;

    private String uid;

    private String businessType;

    private Integer limit;

    private String sceneType;

    private String operation;

    private String reason;

    public Integer getLimit() {
        return limit * 100;
    }
}
