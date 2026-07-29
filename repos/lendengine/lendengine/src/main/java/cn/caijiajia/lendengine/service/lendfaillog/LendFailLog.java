package cn.caijiajia.lendengine.service.lendfaillog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: guoxijin
 * @Date: 2018/6/25 15:57
 * @Description:
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendFailLog {
    private String uid;
    private String orderNo;
    private String assetBank;
    private String assetProductId;
    private String failedReason;
    private String content;
}
