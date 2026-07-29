package cn.caijiajia.accountingoperation.common.resp.ares;

import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 响应基类
 *
 * @author: wuqingwu
 * @create: 2025年09月19日11:46:14
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseResp {
    private Integer code;
    private String message;
}
