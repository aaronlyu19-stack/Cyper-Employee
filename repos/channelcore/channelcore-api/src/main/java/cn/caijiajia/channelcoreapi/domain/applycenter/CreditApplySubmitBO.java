package cn.caijiajia.channelcoreapi.domain.applycenter;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 进件申请提交业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplySubmitBO {

    /**
     * 用户uid
     */
    private String uid;
    /**
     * 用户lawId
     */
    private String lawId;
    /**
     * 是否进件成功
     */
    private Indicator success;
    /**
     * 异常编码
     */
    private String errorCode;
    /**
     * 异常消息 进件提交失败时返回失败原因
     */
    private String returnMessage;
    /**
     * 资方bank
     */
    private String assetBank;
    /**
     * 资方bankId
     */
    private String assetId;

    /**
     * 处理状态
     */
    private String processStatus;

}
