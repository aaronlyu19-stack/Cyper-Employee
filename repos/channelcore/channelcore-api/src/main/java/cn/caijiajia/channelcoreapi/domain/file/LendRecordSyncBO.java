package cn.caijiajia.channelcoreapi.domain.file;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * Copyright (C) 2025/12/23 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/12/23 11:56
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 借款记录同步业务对象
 * @datetime 2025/12/23 11:56
 **/
@Getter
@Setter
@ToString
public class LendRecordSyncBO {
    /**
     * 批次号，格式：RD_MZYH-20251224-0
     */
    private String batchNo;
}
