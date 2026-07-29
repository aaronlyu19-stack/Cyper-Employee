package cn.caijiajia.fundcore.bo.filetransform;

import lombok.Getter;
import lombok.Setter;
/**
 *等于文件重传的方式 你可以定义自身的重传数据的获取方式 支持s3:桶//s3 mysql:table// string://
 * 重传数据的执行方式 groovy:// spel:// 等等
 * 重传结果的通知方式
 */
@Getter
@Setter
public class FileReTransBo {
    private String source;
    private String execWay;
    private String resultNoticeWay;
}
