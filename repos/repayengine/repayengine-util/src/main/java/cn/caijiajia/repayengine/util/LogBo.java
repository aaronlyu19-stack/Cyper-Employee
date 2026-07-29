package cn.caijiajia.repayengine.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2018-12-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogBo {
    private String requestId;
    private String uid;
    private String errorMsg;
}
