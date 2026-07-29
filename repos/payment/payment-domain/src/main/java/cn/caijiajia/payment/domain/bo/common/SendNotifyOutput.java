package cn.caijiajia.payment.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 发送通知结果
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendNotifyOutput {

    private String code;

}
