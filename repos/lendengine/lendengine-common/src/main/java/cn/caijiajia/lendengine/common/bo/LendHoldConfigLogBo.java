package cn.caijiajia.lendengine.common.bo;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendHoldConfigLogBo {

    private String message;

    private Date recordTime;

    private String operateSource;
}
