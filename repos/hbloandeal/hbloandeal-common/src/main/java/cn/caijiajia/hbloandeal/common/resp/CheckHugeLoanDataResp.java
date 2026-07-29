package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckHugeLoanDataResp {

    /**
     * 是否提交
     */
    private Boolean submitted;

    /**
     * 跳转链接
     */
    private String jumpUrl;

}