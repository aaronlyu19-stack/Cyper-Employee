package cn.caijiajia.fundcore.bo.gatewaybo;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransResult {
    private Boolean isSuccess;
    private String code;
    private String desc;
    private String message;
}


