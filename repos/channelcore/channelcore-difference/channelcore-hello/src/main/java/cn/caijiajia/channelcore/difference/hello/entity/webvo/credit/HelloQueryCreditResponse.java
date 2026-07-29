package cn.caijiajia.channelcore.difference.hello.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

import java.util.List;

/**
 * @author xun.wang
 * @description QueryCreditResponse
 * @date 2020/7/17 3:42 下午
 */
@Data
public class HelloQueryCreditResponse extends HelloResponseBody {
    private static final long serialVersionUID = 1253948126009563614L;
    private Integer rateCode;//合作方用户ID

    private Integer intRate;//申请请求流水号

    private Integer creditQuota;

    private Integer availableQuota;

    private String validateTime;//授信有效结束2019-07-0900:00:00

    private String inValidateTime;//授信拒绝冷静期,被拒绝后在此时间戳之前此C用户无法再申请(拒绝时返回)2019-07-0900:00:00

    private String msg;

    private List<Integer> period;
}
