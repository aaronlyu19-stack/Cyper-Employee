package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HugeLoanJumpUrlResp {

    // 魔方标签
    public String magicLabel;

    // 跳转链接
    public String jumpUrl;

}
