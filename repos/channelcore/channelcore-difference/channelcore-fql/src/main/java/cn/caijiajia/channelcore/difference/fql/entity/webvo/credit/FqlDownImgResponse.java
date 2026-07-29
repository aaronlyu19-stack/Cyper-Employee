package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * <pre>
 * 授信pcr文件下载请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlDownImgResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -740553500509973812L;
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
        return ResCode.SUCCESS.getCode().toString().equals(rspCode);
    }
}
