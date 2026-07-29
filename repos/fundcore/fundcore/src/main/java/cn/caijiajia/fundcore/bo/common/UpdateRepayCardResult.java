package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description 更新还款卡信息结果类
 * @Author zhuangyusong
 * @Date 2020/2/19 2:18 下午
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRepayCardResult implements IBaseResult, Serializable {
    // 执行状态
    private StatusEnum status;
    // 返回码
    private String retCode;
    // 返回内容
    private String retMsg;
}
