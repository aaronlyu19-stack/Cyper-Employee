package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.bo.TransLogDom;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2019/10/28 19:53
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FetchSuccessTransLogResp {

    private TransLogDom transLog;
}
