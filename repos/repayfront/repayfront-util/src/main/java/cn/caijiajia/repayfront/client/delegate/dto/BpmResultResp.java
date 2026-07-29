package cn.caijiajia.repayfront.client.delegate.dto;

import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/3/17
 */
@Data
public class BpmResultResp {

    private BpmStatus status;

    private String msg;

    private String statusMsg;
}
