package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 文件传输信息节点
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 13:50
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferNode {


    /**
     * 传输流水号
     */
    private String bizSerial;

    /**
     * 文件名称-待上传文件的全路径
     */
    private String fileName;

    /**
     * 文件网关传输接口
     */
    private String interfaceId;

    private String destPath;

    /**
     * 扩展项，可用于文件网关的占位替换
     */
    private Map<String, Object> ext;

    /**
     * 后续传输节点
     */
    private FileTransferNode next;

    private String bank;

    private String uid;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
