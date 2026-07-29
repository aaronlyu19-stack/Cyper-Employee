package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import lombok.*;

/**
 * 解绑卡校验响应
 * 用于解绑卡前置校验场景的响应对象
 * 继承 BaseResp（包含 hbCode 和 message 字段）
 * 与 UnBindCardResp 结构一致，但语义不同：
 * 1. 仅返回业务规则校验结果
 * 2. 不包含实际解绑操作的结果
 *
 * @author: wuqingwu
 * @create: 2026/01/05 14:28
 */
@Getter
@Setter
@Builder
public class UnBindCardCheckResp extends BaseResp {
}