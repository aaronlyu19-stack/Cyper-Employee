package cn.caijiajia.fundcore.bo.req;

import cn.caijiajia.fundcore.enums.SetResultFundStatusEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单置结果请求参数
 */
@Getter
@Setter
@NoArgsConstructor
public class SetResultRequest {

    @NotNull(message = "bank is null")
    private String bank;
    /**
     * 需要置结果订单的bizSerial
     */
    @NotNull
    private List<String> bizSerialList;
    @NotNull(message = "status is null")
    private SetResultFundStatusEnum status;
    @NotNull(message = "message is null")
    private String message;

}
