package cn.caijiajia.channelcore.difference.zhongan.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/*
 * 众安响应基类
 * */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganResponseBody extends RestFulResponseBody {
    private static final long serialVersionUID = -3967203667569987613L;
    private String respCode = "0000";
    private String respMsg = "业务成功";
    private String reqNo = HttpReqContextLocal.get()==null?"":
            HttpReqContextLocal.get().getArguments().get("reqNo")==null?"":
            HttpReqContextLocal.get().getArguments().get("reqNo").toString();
    private String respNo = UUID.randomUUID().toString();
    //具体返回结果
    private Object result;
}
