package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardResp;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardBo implements IBankAware {

    /**
     * 资方字段
     */
    @NotBlank
    @NotEmpty
    private String bank;

    /**
     * 业务流水ID
     */
    private String transSerial;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 绑卡申请请求参数
     */
    private TryBindCardReq tryBindCardReq;

    /**
     * 绑卡提交请求参数
     */
    private ConfirmBindCardReq confirmBindCardReq;

    /**
     * 绑卡申请返回参数
     */
    private TryBindCardResp tryBindCardResp;

    /**
     * 资方绑卡结果
     */
    private ConfirmBindCardResult confirmBindCardResult;

    /**
     * 绑卡提交返回参数
     */
    private ConfirmBindCardResp confirmBindCardResp;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
