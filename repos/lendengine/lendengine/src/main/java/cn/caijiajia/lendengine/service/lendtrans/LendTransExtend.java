package cn.caijiajia.lendengine.service.lendtrans;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/5/22 17:48
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTransExtend {
    private String lendTransId;
    private String key;
    private String value;
}
