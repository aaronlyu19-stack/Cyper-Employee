package cn.caijiajia.fundcore.bo.common;


import lombok.*;

/**
 * 文件信息
 *
 * @Author wangjingyuan
 * @Date 2019-04-25 10:55
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileInfo {

    /**
     * 文件内容
     */
    private String file;

    /**
     *
     */
    private byte[] bytes;
    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件id
     */
    private String fileCode;

    /**
     * md5码
     */
    private String md5;
}