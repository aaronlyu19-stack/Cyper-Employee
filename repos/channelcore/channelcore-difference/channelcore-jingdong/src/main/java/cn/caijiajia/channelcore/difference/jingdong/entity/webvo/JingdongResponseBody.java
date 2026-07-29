package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JingdongResponseBody<T extends JingdongBizInfo> extends RestFulResponseBody {
    private static final long serialVersionUID = -7811606449562122921L;
    /** 系统处理信息 **/
    private JingdongSysInfo sysInfo =new JingdongSysInfo();
    /** 业务信息 **/
    private T bizInfo ;
}
