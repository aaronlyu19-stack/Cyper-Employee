package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.tcfq.constants.ResCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

/**
 * <pre>
 * 授信pcr文件下载请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqDownImgResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 8472502621073171399L;
    /**
     * 应答/错误代码
     * 交易动作代码为1是必填,010A00代表成功，其他代表失败
     */
    private String rspCode;
    /**
     * 应答/错误描述
     * 交易动作代码为1是必填
     */
    private String rspDesc;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 文件内容
     * base64编码文件
     */
    private String fileContent;

    public boolean success() {
        return StringUtils.isNotBlank(rspCode) && ResCode.SUCCESS.getCode().equals(rspCode);
    }
}
