package cn.caijiajia.fundcore.bo.req;

import cn.caijiajia.fundcore.enums.FileOperateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件操作REQ
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileOperateReq {
    //根据OSS补协议生成、协议上传、协议回灌
    /**
     * 资方
     */
    private String bank;

    /**
     * OSS路径
     */
    private String ossPath;

    /**
     * OSS桶名
     */
    private String ossBucket;

    /**
     * 文件操作类型：
     * IMAGEFILE_UPLOAD - 上传影像资料
     * CONTRACTFILE_UPLOAD - 不生成只上传协议
     * CONTRACTFILE_GENERATE - 生成协议
     * CONTRACT_RECHARGE - 协议回灌
     */
    private String fileOperate;

    /**
     * 协议回灌列表
     */
    private List<ContractRechageBo> contractRechageBoList;

    @Data
    public static class ContractRechageBo{

        //根据订单、协议模板补协议回灌
        /**
         * 订单号
         */
        private String stageOrderNo;

        /**
         * 协议模板code
         */
        private String contractTemplateCode;

        /**
         * 数禾文件名
         */
        private String shuheFileName;

        /**
         * 文件目标日期（如果传了指定日期，就拉取指定日期的文件）
         * 对于SFTP路径多参数的协议，协议文件日期存在3种情况：
         * 1.授信日期或放款日期
         * 2.当前日期
         * 3.非1、2的其他任意日期
         */
        private String bizDate;

    }




}