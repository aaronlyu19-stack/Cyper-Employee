package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
/**
 * 文件传输类型枚举类
 * 用于定义文件传输的类型，包括HTTP、HTTP2和SFTP
 */
@Getter
@AllArgsConstructor
public enum FileTransferType {
    /**
     * HTTP传输类型
     */
    HTTP("http"),
    /**
     * HTTP2传输类型
     */
    HTTP2("http2"),
    /**
     * SFTP传输类型
     * 使用Secure File Transfer Protocol进行文件传输，强调数据传输的安全性
     */
    SFTP("sftp");

    private String transferType;
}
