package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RebuildLendRecordResponse {
    private String status ; //状态SUCCESS：成功 FAILED：失败
    private String message; //失败原因  失败时返回
}
