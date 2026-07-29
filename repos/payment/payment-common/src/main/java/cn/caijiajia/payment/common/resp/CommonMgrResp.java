package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonMgrResp {

    private String msg;

    private int errorCode;

    private boolean success;
}
