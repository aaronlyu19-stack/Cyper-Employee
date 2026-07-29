package cn.caijiajia.channelcore.difference.jingdong.entity;

import static cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode.SUCCESS;
import java.util.Date;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongSysInfo extends RestFulResponseBody {
	private static final long serialVersionUID = -7811606449562122921L;
	/** 系统处理信息 **/
    @Builder.Default
    private String sysCode = SUCCESS.getCode();
    /** 系统处理编码 **/
    @Builder.Default
    private String sysMsg = SUCCESS.getMsg();
    /** 系统处理时间 **/
    @Builder.Default
    private String sysTime = DateUtil.convertSimpleTimeString(new Date());
}
