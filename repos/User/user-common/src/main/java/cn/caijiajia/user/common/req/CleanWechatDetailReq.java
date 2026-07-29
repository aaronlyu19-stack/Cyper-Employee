package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Data
public class CleanWechatDetailReq extends PageBaseReq {

    private String executeStatus;

    private String bindStatus;

    private String batchNo;

}

