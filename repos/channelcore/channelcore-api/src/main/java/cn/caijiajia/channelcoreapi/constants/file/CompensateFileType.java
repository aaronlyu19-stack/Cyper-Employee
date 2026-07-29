package cn.caijiajia.channelcoreapi.constants.file;

import lombok.Getter;

/**
 * <p>
 * Copyright (C) 2025/10/15 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/15 20:12
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 代偿文件类型
 * @datetime 2025/10/15 20:12
 **/
@Getter
public enum CompensateFileType {
    LOAN("回购"),
    TERM("代偿");
    private final String fileType;
    CompensateFileType(String fileType) {
        this.fileType = fileType;
    }
}

